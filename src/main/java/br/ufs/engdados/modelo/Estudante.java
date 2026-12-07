package br.ufs.engdados.modelo;

public class Estudante {

	private String matEstudante; // PK (varchar(7) no relacional)
	private Long cpf; // FK para usuario; pode ser NULL
	private Double mc; // pode ser NULL
	private Integer anoIngresso; // pode ser NULL

	public Estudante() {
	}

	public Estudante(String matEstudante, Long cpf, Double mc, Integer anoIngresso) {
		this.matEstudante = matEstudante;
		this.cpf = cpf;
		this.mc = mc;
		this.anoIngresso = anoIngresso;
	}

	public String getMatEstudante() { return matEstudante; }
	public void setMatEstudante(String matEstudante) { this.matEstudante = matEstudante; }
	public Long getCpf() { return cpf; }
	public void setCpf(Long cpf) { this.cpf = cpf; }
	public Double getMc() { return mc; }
	public void setMc(Double mc) { this.mc = mc; }
	public Integer getAnoIngresso() { return anoIngresso; }
	public void setAnoIngresso(Integer anoIngresso) { this.anoIngresso = anoIngresso; }

	@Override
	public String toString() {
		return String.format("Matrícula: %s | CPF: %s | MC: %s | Ano de ingresso: %s",
				matEstudante, cpf, mc, anoIngresso);
	}
}
