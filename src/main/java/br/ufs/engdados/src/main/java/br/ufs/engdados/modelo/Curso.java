package br.ufs.engdados.modelo;

public class Curso {

	// Valores aceitos (os mesmos ENUMs do PostgreSQL); quem garante é o validador da coleção no MongoDB
	public static final String GRAUS = "Bacharelado, Licenciatura Plena";
	public static final String TURNOS = "Matutino, Vespertino, Noturno, Turno Indefinido";
	public static final String NIVEIS = "Graduação, Mestrado, Doutorado, Lato";

	private int id; // idCurso (SERIAL no PostgreSQL) -> _id no MongoDB
	private String nome;
	private String grau;
	private String turno;
	private String campus;
	private String nivel;

	public Curso() {
	}

	public Curso(int id, String nome, String grau, String turno, String campus, String nivel) {
		this.id = id;
		this.nome = nome;
		this.grau = grau;
		this.turno = turno;
		this.campus = campus;
		this.nivel = nivel;
	}

	public int getId() { return id; }
	public void setId(int id) { this.id = id; }
	public String getNome() { return nome; }
	public void setNome(String nome) { this.nome = nome; }
	public String getGrau() { return grau; }
	public void setGrau(String grau) { this.grau = grau; }
	public String getTurno() { return turno; }
	public void setTurno(String turno) { this.turno = turno; }
	public String getCampus() { return campus; }
	public void setCampus(String campus) { this.campus = campus; }
	public String getNivel() { return nivel; }
	public void setNivel(String nivel) { this.nivel = nivel; }

	@Override
	public String toString() {
		return String.format("ID: %d | Nome: %s | Grau: %s | Turno: %s | Campus: %s | Nível: %s",
				id, nome, grau, turno, campus, nivel);
	}
}
