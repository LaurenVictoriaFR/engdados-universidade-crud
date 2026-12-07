# Engenharia de Dados – Trabalho Prático (UFS)

CRUD em Java sobre o esquema `universidade` no PostgreSQL e no MongoDB, e carga de um esquema estrela de turmas de graduação com o Apache Hop.

Professor: André Britto de Carvalho. Grupo: Ana Beatriz, Lauren e Matheus.

## Onde está cada parte

| Parte | Pasta | Conteúdo |
|---|---|---|
| 1. CRUD relacional (PostgreSQL) | [`src/main/java/br/ufs/engdados/relacional`](src/main/java/br/ufs/engdados/relacional) | Menus e DAOs de `usuario`, `professor`, `turma` e `leciona` |
| 2. CRUD MongoDB | [`src/main/java/br/ufs/engdados/mongo`](src/main/java/br/ufs/engdados/mongo) | Menus e DAOs de `usuario`, `estudante`, `curso` e `vinculo`, e os esquemas das coleções |
| 2. Carga PostgreSQL → MongoDB | [`src/main/java/br/ufs/engdados/migracao`](src/main/java/br/ufs/engdados/migracao) e [`mongo/`](mongo) | Cópia dos dados originais |
| 3. Esquema estrela e ETL | [`sql/`](sql), [`hop/`](hop) e [`docs/`](docs) | DDL, usuário do ETL, pipelines e workflow |

Código usado pelas duas versões do CRUD: `config` (conexões), `modelo` (classes de dados) e `util` (leitura do teclado), em [`src/main/java/br/ufs/engdados`](src/main/java/br/ufs/engdados).

## Preparação

- Java 21 e Maven (no Eclipse: *Maven > Update Project*).
- Copie `db.properties.example` para `db.properties` na raiz e preencha os dados do RDS e da EC2. Esse arquivo não vai para o git.

## Parte 1 – CRUD relacional

Execute a classe com *Run As > Java Application*.

| Classe (pacote `relacional`) | Tabelas |
|---|---|
| `Main` | `usuario` |
| `MainProfessor` | `professor` |
| `MainTurmaLeciona` | `turma` e `leciona` |

## Parte 2 – CRUD MongoDB

| Classe (pacote `mongo`) | Coleções |
|---|---|
| `MainMongo` | `usuario` |
| `MainEstudanteMongo` | `estudante` |
| `MainMongoCursoVinculo` | `curso` e `vinculo` |

### Carga inicial

Nesta ordem:

1. `mongo/mongo_setup.js` (com `mongosh`): `curso`, `vinculo`, `projeto`, `plano` e `contadores`. **Apaga e recria essas coleções.**
2. `migracao.MigracaoUsuarios`: `usuario`.
3. `migracao.MigracaoUniversidade`: `departamento`, `disciplina`, `semestre`, `turma` (com `leciona`), `sala`, `horario`, `alocacao`, `cursa` e `estudante`.
4. `migracao.MigracaoAcademica`: `professor`.

## Parte 3 – Esquema estrela e Apache Hop

1. Crie o banco `dw_universidade` e rode `sql/estrela_ddl.sql` nele.
2. Rode `sql/etl_usuario.sql`, bloco a bloco, trocando a senha de exemplo.
3. No Apache Hop 2.20, adicione a pasta `hop/` como projeto e crie um ambiente com as variáveis `DB_HOST`, `DB_PORT`, `DB_USER`, `DB_PASSWORD`, `DB_UNIVERSIDADE`, `DB_DW`, `MONGO_HOST`, `MONGO_PORT`, `MONGO_DB` e `CSV_DIR`.
4. Coloque em `CSV_DIR` os CSVs de dados.ufs.br (unidades, componentes curriculares, docentes e turmas de 2020 a 2026).
5. Execute `hop/workflows/wf_carga_estrela.hwf`.

O modelo estrela e as regras de carga estão em [`docs/estrela_der.md`](docs/estrela_der.md).
