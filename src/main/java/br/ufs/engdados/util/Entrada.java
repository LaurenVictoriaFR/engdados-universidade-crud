package br.ufs.engdados.util;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

import br.ufs.engdados.modelo.Usuario;
import br.ufs.engdados.relacional.UsuarioDAO;

/*
 * Leitura e validação dos dados digitados no console, compartilhada pelos menus.
 */
public class Entrada {

	private static final Scanner in = new Scanner(System.in);

	public static String lerTexto(String msg) {
		System.out.print(msg);
		return in.nextLine().trim();
	}

	private static String lerObrigatorio(String msg) {
		while (true) {
			String s = lerTexto(msg);
			if (!s.isEmpty()) return s;
			System.out.println("Campo obrigatório.");
		}
	}

	public static int lerInt(String msg) {
		while (true) {
			try {
				return Integer.parseInt(lerTexto(msg));
			} catch (NumberFormatException e) {
				System.out.println("Digite um número.");
			}
		}
	}

	public static long lerLong(String msg) {
		while (true) {
			try {
				return Long.parseLong(lerTexto(msg));
			} catch (NumberFormatException e) {
				System.out.println("Digite apenas números.");
			}
		}
	}

	public static LocalDate lerData(String msg, LocalDate padrao) {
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

	public static List<String> separar(String s) {
		List<String> r = new ArrayList<>();
		if (s.isEmpty()) return r;
		Arrays.stream(s.split(",")).map(String::trim).filter(x -> !x.isEmpty()).forEach(r::add);
		return r;
	}

	public static Usuario lerNovoUsuario() {
		Usuario u = new Usuario();
		u.setCpf(lerLong("CPF (somente números, até 13 dígitos): "));
		u.setNome(lerObrigatorio("Nome: "));
		u.setDataNascimento(lerData("Data de nascimento (AAAA-MM-DD): ", null));
		u.setEmails(separar(lerTexto("Emails (separados por vírgula): ")));
		u.setTelefones(separar(lerTexto("Telefones (separados por vírgula): ")));
		// Login vazio vira null, para não contar como repetido no índice único
		String login = lerTexto("Login: ");
		u.setLogin(login.isEmpty() ? null : login);
		u.setSenha(UsuarioDAO.hashSenha(lerTexto("Senha: ")));
		return u;
	}

	// Enter em branco mantém o valor atual do campo
	public static void editarUsuario(Usuario u) {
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
	}
}
