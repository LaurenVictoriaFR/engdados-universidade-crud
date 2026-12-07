package br.ufs.engdados.modelo;

import java.time.LocalDate;

public class Professor {

	private String matProfessor; // PK, VARCHAR(7)
	private Long cpf; // FK para usuario; fica NULL se o usuário for excluído (ON DELETE SET NULL)
	private String nome; // vem do JOIN com usuario (somente leitura, não é coluna de professor)
	private String departamento; // FK para departamento.cod_depto (VARCHAR(5)), pode ser NULL
	private TipoFormacao formacao;
	private LocalDate dataAdmissao;
	private TipoJornada jornada; // coluna tipo_jornada_trabalho
	private Double salario;

	public Professor() {
	}

	public Professor(String matProfessor, Long cpf, String nome, String departamento, TipoFormacao formacao,
			LocalDate dataAdmissao, TipoJornada jornada, Double salario) {
		this.matProfessor = matProfessor;
		this.cpf = cpf;
		this.nome = nome;
		this.departamento = departamento;
		this.formacao = formacao;
		this.dataAdmissao = dataAdmissao;
		this.jornada = jornada;
		this.salario = salario;
	}

	public String getMatProfessor() { return matProfessor; }
	public void setMatProfessor(String matProfessor) { this.matProfessor = matProfessor; }
	public Long getCpf() { return cpf; }
	public void setCpf(Long cpf) { this.cpf = cpf; }
	public String getNome() { return nome; }
	public void setNome(String nome) { this.nome = nome; }
	public String getDepartamento() { return departamento; }
	public void setDepartamento(String departamento) { this.departamento = departamento; }
	public TipoFormacao getFormacao() { return formacao; }
	public void setFormacao(TipoFormacao formacao) { this.formacao = formacao; }
	public LocalDate getDataAdmissao() { return dataAdmissao; }
	public void setDataAdmissao(LocalDate dataAdmissao) { this.dataAdmissao = dataAdmissao; }
	public TipoJornada getJornada() { return jornada; }
	public void setJornada(TipoJornada jornada) { this.jornada = jornada; }
	public Double getSalario() { return salario; }
	public void setSalario(Double salario) { this.salario = salario; }

	@Override
	public String toString() {
		return String.format("Matrícula: %s | CPF: %s | Nome: %s | Depto: %s | Formação: %s | Admissão: %s | Jornada: %s | Salário: %s",
				matProfessor, cpf, nome, departamento, formacao, dataAdmissao, jornada, salario);
	}
}
