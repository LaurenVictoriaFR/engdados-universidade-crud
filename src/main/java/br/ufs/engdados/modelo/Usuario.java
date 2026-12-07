package br.ufs.engdados.modelo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/*
 * Classe que representa um usuário, usada no CRUD relacional e no do MongoDB.
 */
public class Usuario {

	private long cpf; // NUMERIC(13)
	private String nome;
	private LocalDate dataNascimento;
	private List<String> emails = new ArrayList<>();
	private List<String> telefones = new ArrayList<>();
	private String login;
	private String senha; // hash MD5 (32 chars)

	public Usuario() {
	}

	public Usuario(long cpf, String nome, LocalDate dataNascimento, List<String> emails,
			List<String> telefones, String login, String senha) {
		this.cpf = cpf;
		this.nome = nome;
		this.dataNascimento = dataNascimento;
		this.emails = emails;
		this.telefones = telefones;
		this.login = login;
		this.senha = senha;
	}

	public long getCpf() { return cpf; }
	public void setCpf(long cpf) { this.cpf = cpf; }
	public String getNome() { return nome; }
	public void setNome(String nome) { this.nome = nome; }
	public LocalDate getDataNascimento() { return dataNascimento; }
	public void setDataNascimento(LocalDate dataNascimento) { this.dataNascimento = dataNascimento; }
	public List<String> getEmails() { return emails; }
	public void setEmails(List<String> emails) { this.emails = emails; }
	public List<String> getTelefones() { return telefones; }
	public void setTelefones(List<String> telefones) { this.telefones = telefones; }
	public String getLogin() { return login; }
	public void setLogin(String login) { this.login = login; }
	public String getSenha() { return senha; }
	public void setSenha(String senha) { this.senha = senha; }

	@Override
	public String toString() {
		return String.format("CPF: %d | Nome: %s | Nasc.: %s | Emails: %s | Telefones: %s | Login: %s",
				cpf, nome, dataNascimento, emails, telefones, login);
	}
}
