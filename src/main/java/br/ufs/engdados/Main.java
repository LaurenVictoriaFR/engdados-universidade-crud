package br.ufs.engdados;

import static br.ufs.engdados.util.Entrada.editarUsuario;
import static br.ufs.engdados.util.Entrada.lerInt;
import static br.ufs.engdados.util.Entrada.lerLong;
import static br.ufs.engdados.util.Entrada.lerNovoUsuario;

import java.sql.SQLException;

import br.ufs.engdados.modelo.Usuario;
import br.ufs.engdados.relacional.UsuarioDAO;

/*
 * Menu de console do CRUD de usuário no PostgreSQL (inserir, listar, buscar,
 * atualizar e excluir), com mensagens claras para os erros do banco.
 */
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
				System.out.println(mensagemDeErro(e));
			}
		} while (op != 0);
	}

	// Traduz o SQLState do PostgreSQL (23505 = chave repetida, 08xxx = conexão)
	private static String mensagemDeErro(SQLException e) {
		String estado = e.getSQLState() == null ? "" : e.getSQLState();
		return switch (estado) {
		case "23505" -> e.getMessage().contains("login")
				? "Já existe um usuário com esse login."
				: "Já existe um usuário com esse CPF.";
		case "22003" -> "Dados inválidos: o CPF deve ter até 13 dígitos.";
		case "22001" -> "Dados inválidos: confira os tamanhos de nome (100), login (45) e senha (32).";
		case "23502" -> "Dados inválidos: há um campo obrigatório vazio.";
		default -> estado.startsWith("08")
				? "Não foi possível conectar ao banco: " + e.getMessage()
				: "Erro no banco: " + e.getMessage();
		};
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
