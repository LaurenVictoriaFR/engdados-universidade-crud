package br.ufs.engdados.modelo;

public class Turma {

	private int idTurma; // gerado pela sequência universidade.seq_turma
	private String codDisc; // FK para disciplina
	private Integer numero; // pode ser NULL
	private Integer ano; // (ano, semestre) é a FK composta para semestre; pode ser NULL
	private Integer semestre;

	public Turma() {
	}

	public Turma(int idTurma, String codDisc, Integer numero, Integer ano, Integer semestre) {
		this.idTurma = idTurma;
		this.codDisc = codDisc;
		this.numero = numero;
		this.ano = ano;
		this.semestre = semestre;
	}

	public int getIdTurma() { return idTurma; }
	public void setIdTurma(int idTurma) { this.idTurma = idTurma; }
	public String getCodDisc() { return codDisc; }
	public void setCodDisc(String codDisc) { this.codDisc = codDisc; }
	public Integer getNumero() { return numero; }
	public void setNumero(Integer numero) { this.numero = numero; }
	public Integer getAno() { return ano; }
	public void setAno(Integer ano) { this.ano = ano; }
	public Integer getSemestre() { return semestre; }
	public void setSemestre(Integer semestre) { this.semestre = semestre; }

	@Override
	public String toString() {
		return String.format("Turma: %d | Disciplina: %s | Número: %s | Ano: %s | Semestre: %s",
				idTurma, codDisc, numero, ano, semestre);
	}
}
