/*
 * Cria o esquema estrela no schema dw: dimensões departamento, semestre,
 * disciplina e professor, fato de turmas e ponte entre turma e professor.
 */
CREATE SCHEMA IF NOT EXISTS dw;

CREATE TABLE dw.dim_departamento (
	sk_departamento SERIAL,
	sigla VARCHAR(20) NOT NULL,
	nome VARCHAR(150) NOT NULL,
	CONSTRAINT pk_dim_departamento PRIMARY KEY (sk_departamento),
	CONSTRAINT uq_dim_departamento_sigla UNIQUE (sigla)
);

CREATE INDEX ix_dim_departamento_nome ON dw.dim_departamento (nome);

CREATE TABLE dw.dim_semestre (
	sk_semestre SERIAL,
	ano SMALLINT NOT NULL,
	periodo SMALLINT NOT NULL,
	data_inicio DATE,
	data_fim DATE,
	CONSTRAINT pk_dim_semestre PRIMARY KEY (sk_semestre),
	CONSTRAINT uq_dim_semestre UNIQUE (ano, periodo),
	CONSTRAINT ck_dim_semestre_periodo CHECK (periodo >= 0),
	CONSTRAINT ck_dim_semestre_datas CHECK (data_fim IS NULL OR data_inicio IS NULL OR data_fim >= data_inicio)
);

CREATE TABLE dw.dim_disciplina (
	sk_disciplina SERIAL,
	codigo VARCHAR(20) NOT NULL,
	nome VARCHAR(200) NOT NULL,
	cr_total SMALLINT,
	sk_departamento INT,
	CONSTRAINT pk_dim_disciplina PRIMARY KEY (sk_disciplina),
	CONSTRAINT uq_dim_disciplina_codigo UNIQUE (codigo),
	CONSTRAINT ck_dim_disciplina_cr CHECK (cr_total IS NULL OR cr_total >= 0),
	CONSTRAINT fk_dim_disciplina_departamento FOREIGN KEY (sk_departamento)
		REFERENCES dw.dim_departamento (sk_departamento)
);

CREATE TABLE dw.dim_professor (
	sk_professor SERIAL,
	nome VARCHAR(150) NOT NULL,
	tipo_jornada VARCHAR(30),
	formacao VARCHAR(30),
	sk_departamento_lotacao INT,
	matricula VARCHAR(20),
	CONSTRAINT pk_dim_professor PRIMARY KEY (sk_professor),
	CONSTRAINT uq_dim_professor_matricula UNIQUE (matricula),
	CONSTRAINT fk_dim_professor_departamento FOREIGN KEY (sk_departamento_lotacao)
		REFERENCES dw.dim_departamento (sk_departamento)
);

CREATE INDEX ix_dim_professor_nome ON dw.dim_professor (nome);

CREATE TABLE dw.fato_turma (
	sk_fato BIGSERIAL,
	sk_semestre INT NOT NULL,
	sk_disciplina INT NOT NULL,
	sk_departamento INT,
	codigo_turma VARCHAR(30) NOT NULL,
	situacao VARCHAR(20),
	fonte VARCHAR(12) NOT NULL,
	num_matriculados INT,
	media_notas NUMERIC(4,2),
	num_aprovados INT,
	num_reprovados INT,
	CONSTRAINT pk_fato_turma PRIMARY KEY (sk_fato),
	CONSTRAINT fk_fato_semestre FOREIGN KEY (sk_semestre) REFERENCES dw.dim_semestre (sk_semestre),
	CONSTRAINT fk_fato_disciplina FOREIGN KEY (sk_disciplina) REFERENCES dw.dim_disciplina (sk_disciplina),
	CONSTRAINT fk_fato_departamento FOREIGN KEY (sk_departamento) REFERENCES dw.dim_departamento (sk_departamento),
	CONSTRAINT ck_fato_fonte CHECK (fonte IN ('POSTGRESQL', 'MONGODB', 'CSV')),
	CONSTRAINT ck_fato_matriculados CHECK (num_matriculados IS NULL OR num_matriculados >= 0),
	CONSTRAINT ck_fato_media CHECK (media_notas IS NULL OR media_notas BETWEEN 0 AND 10),
	CONSTRAINT ck_fato_aprovados CHECK (num_aprovados IS NULL OR num_aprovados >= 0),
	CONSTRAINT ck_fato_reprovados CHECK (num_reprovados IS NULL OR num_reprovados >= 0),
	CONSTRAINT ck_fato_resultado CHECK (COALESCE(num_aprovados, 0) + COALESCE(num_reprovados, 0) <= COALESCE(num_matriculados, 0))
);

CREATE INDEX ix_fato_turma_chave ON dw.fato_turma (sk_disciplina, codigo_turma, sk_semestre);
CREATE INDEX ix_fato_semestre ON dw.fato_turma (sk_semestre);
CREATE INDEX ix_fato_departamento ON dw.fato_turma (sk_departamento);

CREATE TABLE dw.ponte_turma_professor (
	sk_fato BIGINT NOT NULL,
	sk_professor INT NOT NULL,
	CONSTRAINT pk_ponte_turma_professor PRIMARY KEY (sk_fato, sk_professor),
	CONSTRAINT fk_ponte_fato FOREIGN KEY (sk_fato) REFERENCES dw.fato_turma (sk_fato) ON DELETE CASCADE,
	CONSTRAINT fk_ponte_professor FOREIGN KEY (sk_professor) REFERENCES dw.dim_professor (sk_professor)
);

CREATE INDEX ix_ponte_professor ON dw.ponte_turma_professor (sk_professor);
