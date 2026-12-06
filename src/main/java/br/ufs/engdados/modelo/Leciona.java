package br.ufs.engdados.modelo;

public class Leciona {

	private int idTurma; // PK composta (id_turma, mat_professor)
	private String matProfessor;

	public Leciona() {
	}

	public Leciona(int idTurma, String matProfessor) {
		this.idTurma = idTurma;
		this.matProfessor = matProfessor;
	}

	public int getIdTurma() { return idTurma; }
	public void setIdTurma(int idTurma) { this.idTurma = idTurma; }
	public String getMatProfessor() { return matProfessor; }
	public void setMatProfessor(String matProfessor) { this.matProfessor = matProfessor; }

	@Override
	public String toString() {
		return String.format("Turma: %d | Professor (matrícula): %s", idTurma, matProfessor);
	}
}
