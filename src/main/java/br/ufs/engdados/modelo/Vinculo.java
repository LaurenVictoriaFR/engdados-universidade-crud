package br.ufs.engdados.modelo;

import java.time.LocalDate;

public class Vinculo {

	public static final String STATUS = "Ativo, Cancelada, Formando, Graduado";

	private int id; // idVinculo (SERIAL no PostgreSQL) -> _id no MongoDB
	private String matEstudante; // referência a estudante (validada na aplicação)
	private Integer curso; // referência a curso._id (validada na aplicação); pode ser null
	private LocalDate dataEntrada;
	private String status;
	private LocalDate dataSaida;

	public Vinculo() {
	}

	public Vinculo(int id, String matEstudante, Integer curso, LocalDate dataEntrada, String status,
			LocalDate dataSaida) {
		this.id = id;
		this.matEstudante = matEstudante;
		this.curso = curso;
		this.dataEntrada = dataEntrada;
		this.status = status;
		this.dataSaida = dataSaida;
	}

	public int getId() { return id; }
	public void setId(int id) { this.id = id; }
	public String getMatEstudante() { return matEstudante; }
	public void setMatEstudante(String matEstudante) { this.matEstudante = matEstudante; }
	public Integer getCurso() { return curso; }
	public void setCurso(Integer curso) { this.curso = curso; }
	public LocalDate getDataEntrada() { return dataEntrada; }
	public void setDataEntrada(LocalDate dataEntrada) { this.dataEntrada = dataEntrada; }
	public String getStatus() { return status; }
	public void setStatus(String status) { this.status = status; }
	public LocalDate getDataSaida() { return dataSaida; }
	public void setDataSaida(LocalDate dataSaida) { this.dataSaida = dataSaida; }

	@Override
	public String toString() {
		return String.format("ID: %d | Estudante: %s | Curso: %s | Entrada: %s | Status: %s | Saída: %s",
				id, matEstudante, curso, dataEntrada, status, dataSaida);
	}
}
