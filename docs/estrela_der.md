# Esquema estrela: turmas de graduação

Banco `dw_universidade`, esquema `dw`. DDL em `sql/estrela_ddl.sql`.

```mermaid
erDiagram
    dim_departamento ||--o{ dim_disciplina : "responsavel por"
    dim_departamento ||--o{ dim_professor : "lota"
    dim_departamento ||--o{ fato_turma : "departamento responsavel"
    dim_semestre ||--o{ fato_turma : "ocorre em"
    dim_disciplina ||--o{ fato_turma : "oferta"
    fato_turma ||--o{ ponte_turma_professor : "tem"
    dim_professor ||--o{ ponte_turma_professor : "leciona"

    dim_departamento {
        int sk_departamento PK
        varchar sigla UK
        varchar nome
    }
    dim_semestre {
        int sk_semestre PK
        smallint ano
        smallint periodo
        date data_inicio
        date data_fim
    }
    dim_disciplina {
        int sk_disciplina PK
        varchar codigo UK
        varchar nome
        smallint cr_total
        int sk_departamento FK
    }
    dim_professor {
        int sk_professor PK
        varchar nome
        varchar tipo_jornada
        varchar formacao
        int sk_departamento_lotacao FK
        varchar matricula UK
    }
    fato_turma {
        bigint sk_fato PK
        int sk_semestre FK
        int sk_disciplina FK
        int sk_departamento FK
        varchar codigo_turma
        varchar situacao
        varchar fonte
        int num_matriculados
        numeric media_notas
        int num_aprovados
        int num_reprovados
    }
    ponte_turma_professor {
        bigint sk_fato PK, FK
        int sk_professor PK, FK
    }
```

## Decisões

| Decisão | Escolha | Motivo |
|---|---|---|
| Granularidade do fato | uma linha por turma | as métricas (matriculados, média, aprovados, reprovados) pertencem à turma e não se repetem |
| Professores da turma | tabela ponte `ponte_turma_professor` | uma turma tem vários professores; a ponte liga cada turma a todos eles |
| Turmas incluídas | todas, com a situação registrada | consolidadas, abertas, canceladas, excluídas e interrompidas; quem consulta filtra |
| Chave do departamento | `sigla` (chave natural única) | a disciplina do CSV referencia o departamento pela sigla |
| Semestres | todos os pares (ano, período) das fontes | os CSVs trazem períodos 0, 1, 2, 3 e 4 |
| Chaves | substitutas (`sk_*`, serial) | as dimensões recebem dados de várias fontes |
| Professor | `nome` não é único; `matricula` é única quando existe | o PostgreSQL tem professores homônimos com matrículas diferentes; os do CSV de docentes não têm matrícula e são casados pelo nome |

## Pontos de atenção para os pipelines

- Os pipelines do fato gravam duas tabelas: `fato_turma` (uma linha por turma) e `ponte_turma_professor` (uma linha por turma e professor).
- Fonte PostgreSQL: a chave natural (disciplina, turma, semestre) é única, então `pl_ponte_turma_professor_postgresql` busca o `sk_fato` no fato por essa chave mais `fonte = 'POSTGRESQL'`. Rode antes `pl_fato_turma_postgresql`.
- Fonte CSV: o `sk_fato` deve ser gerado no pipeline (passo "Adicionar sequência" com a sequência `dw.fato_turma_sk_fato_seq`) antes de gravar, para o mesmo valor ir ao fato e à ponte. Não dá para recuperá-lo depois pela chave natural: no CSV de turmas, 192 combinações de disciplina, turma e semestre se repetem (polos e turmas diferentes), e 10 delas se repetem até com o mesmo local.
- Por isso `fato_turma` não tem restrição única pela chave natural. Rodar um pipeline duas vezes duplica as turmas; esvazie as tabelas antes de recarregar.
- Ordem de carga: dimensões (departamento, semestre, disciplina, professor), depois o fato, depois a ponte.
- Turmas sem docente informado (cerca de 0,2% do CSV) ficam no fato sem nenhuma linha na ponte.
- O campo `docentes` do CSV traz vários nomes separados por vírgula; é preciso separá-los em uma linha por professor antes de buscar o `sk_professor` pelo nome.
- `media_notas`, `num_aprovados` e `num_reprovados` só existem para turmas com notas (fonte PostgreSQL); nos CSVs ficam nulos.
- O professor do CSV de docentes é ligado ao da turma pelo nome; o departamento de lotação, pelo nome da unidade. A disciplina é ligada ao departamento pela sigla.
- Para somar alunos, some `num_matriculados` direto no fato: cada turma aparece uma única vez.
- Turmas do PostgreSQL sem ano ou semestre ficam fora do fato. Turmas sem número entram como "TURMA S/N <id>", e números com 3 ou mais dígitos são mantidos inteiros.

## Carga completa

`hop/workflows/wf_carga_estrela.hwf` esvazia o esquema estrela e roda os pipelines na ordem.

- `pl_dim_professor`: PostgreSQL e MongoDB casam pela matrícula; o CSV de docentes casa pelo nome sem acento e só inclui quem não veio dos bancos. Pós-doutorado conta como Doutorado e "sem titulação" fica sem formação. Docentes de turmas de graduação que não estão em nenhuma dessas fontes entram só com o nome.
- Fonte MongoDB do fato: só entram as turmas que ainda não vieram do PostgreSQL, para cada turma aparecer uma única vez.
- Variáveis do ambiente do Hop: `DB_HOST`, `DB_PORT`, `DB_USER`, `DB_PASSWORD`, `DB_UNIVERSIDADE`, `DB_DW`, `CSV_DIR`, `MONGO_HOST`, `MONGO_PORT`, `MONGO_DB`.
- Ainda falta no workflow: o fato com os CSVs de turmas e a versão definitiva de `dim_disciplina`.
