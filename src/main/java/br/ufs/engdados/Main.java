package br.ufs.engdados;

import static br.ufs.engdados.util.Entrada.editarUsuario;
import static br.ufs.engdados.util.Entrada.lerInt;
import static br.ufs.engdados.util.Entrada.lerLong;
import static br.ufs.engdados.util.Entrada.lerNovoUsuario;

import java.sql.SQLException;

import br.ufs.engdados.modelo.Usuario;
import br.ufs.engdados.relacional.UsuarioDAO;

public class Main {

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
		usuarioDAO.inserir(lerNovoUsuario());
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
		editarUsuario(u);
		System.out.println(usuarioDAO.atualizar(u) ? "Usuário atualizado." : "Nada foi alterado.");
	}

	private static void excluir() throws SQLException {
		System.out.println(usuarioDAO.excluir(lerLong("CPF a excluir: ")) ? "Usuário excluído." : "Não encontrado.");
	}
}
