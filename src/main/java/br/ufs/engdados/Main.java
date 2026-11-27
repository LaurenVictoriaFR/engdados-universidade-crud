package br.ufs.engdados;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

import br.ufs.engdados.modelo.Usuario;
import br.ufs.engdados.relacional.UsuarioDAO;

public class Main {

	private static final Scanner in = new Scanner(System.in);
	private static final UsuarioDAO usuarioDAO = new UsuarioDAO();

	public static void main(String[] args) {
		int op;
		do {
			System.out.println("\n=== CRUD Relacional - Usuário ===");
			System.out.println("1 - Inserir  2 - Listar  3 - Buscar por CPF  4 - Atualizar  5 - Excluir  0 - Sair");
			op = lerInt("Opção: ");
			try {
				switch (op) {
				case 1 -> inserir();
				case 2 -> usuarioDAO.listar().forEach(System.out::println);
				case 3 -> buscar();
				case 4 -> atualizar();
				case 5 -> excluir();
				case 0 -> System.out.println("Até mais!");
				default -> System.out.println("Opção inválida.");
				}
			} catch (SQLException e) {
				System.out.println("Erro no banco: " + e.getMessage());
			}
		} while (op != 0);
	}

	private static void inserir() throws SQLException {
		Usuario u = new Usuario();
		u.setCpf(lerLong("CPF (somente números, até 13 dígitos): "));
		u.setNome(lerTexto("Nome: "));
		u.setDataNascimento(lerData("Data de nascimento (AAAA-MM-DD): ", null));
		u.setEmails(separar(lerTexto("Emails (separados por vírgula): ")));
		u.setTelefones(separar(lerTexto("Telefones (separados por vírgula): ")));
		u.setLogin(lerTexto("Login: "));
		u.setSenha(UsuarioDAO.hashSenha(lerTexto("Senha: ")));
		usuarioDAO.inserir(u);
		System.out.println("Usuário inserido.");
	}

	private static void buscar() throws SQLException {
		Usuario u = usuarioDAO.buscarPorCpf(lerLong("CPF: "));
		System.out.println(u == null ? "Não encontrado." : u);
	}

	private static void atualizar() throws SQLException {
		Usuario u = usuarioDAO.buscarPorCpf(lerLong("CPF do usuário a atualizar: "));
		if (u == null) {
			System.out.println("Não encontrado.");
			return;
		}
		System.out.println("Atual: " + u + "\n(Enter mantém o valor atual)");
		String nome = lerTexto("Nome [" + u.getNome() + "]: ");
		if (!nome.isEmpty()) u.setNome(nome);
		u.setDataNascimento(lerData("Nascimento [" + u.getDataNascimento() + "]: ", u.getDataNascimento()));
		String emails = lerTexto("Emails [" + u.getEmails() + "]: ");
		if (!emails.isEmpty()) u.setEmails(separar(emails));
		String tels = lerTexto("Telefones [" + u.getTelefones() + "]: ");
		if (!tels.isEmpty()) u.setTelefones(separar(tels));
		String login = lerTexto("Login [" + u.getLogin() + "]: ");
		if (!login.isEmpty()) u.setLogin(login);
		String senha = lerTexto("Nova senha [manter]: ");
		if (!senha.isEmpty()) u.setSenha(UsuarioDAO.hashSenha(senha));
		System.out.println(usuarioDAO.atualizar(u) ? "Usuário atualizado." : "Nada foi alterado.");
	}

	private static void excluir() throws SQLException {
		long cpf = lerLong("CPF a excluir: ");
		System.out.println(usuarioDAO.excluir(cpf) ? "Usuário excluído." : "Não encontrado.");
	}

	// ---- leitura de entrada ----
	private static String lerTexto(String msg) {
		System.out.print(msg);
		return in.nextLine().trim();
	}

	private static int lerInt(String msg) {
		while (true) {
			try {
				return Integer.parseInt(lerTexto(msg));
			} catch (NumberFormatException e) {
				System.out.println("Digite um número.");
			}
		}
	}

	private static long lerLong(String msg) {
		while (true) {
			try {
				return Long.parseLong(lerTexto(msg));
			} catch (NumberFormatException e) {
				System.out.println("Digite apenas números.");
			}
		}
	}

	private static LocalDate lerData(String msg, LocalDate padrao) {
		while (true) {
			String s = lerTexto(msg);
			if (s.isEmpty()) return padrao;
			try {
				return LocalDate.parse(s);
			} catch (DateTimeParseException e) {
				System.out.println("Formato inválido, use AAAA-MM-DD.");
			}
		}
	}

	private static List<String> separar(String s) {
		List<String> r = new ArrayList<>();
		if (s.isEmpty()) return r;
		Arrays.stream(s.split(",")).map(String::trim).filter(x -> !x.isEmpty()).forEach(r::add);
		return r;
	}
}
