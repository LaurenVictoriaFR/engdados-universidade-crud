/*
 * Esvazia todas as tabelas do esquema estrela e reinicia as chaves, para uma
 * nova carga do zero.
 */
TRUNCATE TABLE
	dw.ponte_turma_professor,
	dw.fato_turma,
	dw.dim_disciplina,
	dw.dim_professor,
	dw.dim_semestre,
	dw.dim_departamento
RESTART IDENTITY;
