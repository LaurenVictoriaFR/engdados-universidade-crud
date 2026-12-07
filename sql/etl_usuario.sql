-- Usuário usado pelos pipelines do Apache Hop (Parte 3).
-- Execute com o usuário administrador (postgres) do RDS, cada bloco no database indicado.
-- Troque TROQUE_ESTA_SENHA por uma senha forte e NÃO a coloque no GitHub.

-- ============================================================
-- BLOCO 1: conectado em qualquer database (o usuário vale para o servidor todo)
-- ============================================================
CREATE USER etl_user WITH PASSWORD 'TROQUE_ESTA_SENHA';

-- ============================================================
-- BLOCO 2: conectado no database dw_universidade (destino: esquema estrela)
-- Leitura e escrita nas dimensões, no fato e na ponte; uso das sequences (sk_*)
-- ============================================================
GRANT CONNECT ON DATABASE dw_universidade TO etl_user;
GRANT USAGE ON SCHEMA dw TO etl_user;
GRANT SELECT, INSERT, UPDATE, DELETE, TRUNCATE ON ALL TABLES IN SCHEMA dw TO etl_user;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA dw TO etl_user;

-- vale para tabelas e sequences criadas depois (pelo usuário que está rodando este script)
ALTER DEFAULT PRIVILEGES IN SCHEMA dw GRANT SELECT, INSERT, UPDATE, DELETE, TRUNCATE ON TABLES TO etl_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA dw GRANT USAGE, SELECT ON SEQUENCES TO etl_user;

-- ============================================================
-- BLOCO 3: conectado no database postgres (origem: esquema relacional universidade)
-- Somente leitura
-- ============================================================
GRANT CONNECT ON DATABASE postgres TO etl_user;
GRANT USAGE ON SCHEMA universidade TO etl_user;
GRANT SELECT ON ALL TABLES IN SCHEMA universidade TO etl_user;

-- ============================================================
-- TESTE (conectado como etl_user em dw_universidade): deve funcionar
--   SELECT count(*) FROM dw.fato_turma;
--   SELECT nextval('dw.fato_turma_sk_fato_seq');
-- e este deve FALHAR (sem permissão de DDL):
--   CREATE TABLE dw.teste (id int);
-- ============================================================
