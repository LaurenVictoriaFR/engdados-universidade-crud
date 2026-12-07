package br.ufs.engdados;

import static br.ufs.engdados.util.Entrada.editarUsuario;
import static br.ufs.engdados.util.Entrada.lerInt;
import static br.ufs.engdados.util.Entrada.lerLong;
import static br.ufs.engdados.util.Entrada.lerNovoUsuario;

import com.mongodb.ErrorCategory;
import com.mongodb.MongoException;
import com.mongodb.MongoWriteException;

import br.ufs.engdados.config.MongoConexao;
import br.ufs.engdados.modelo.Usuario;
import br.ufs.engdados.mongo.UsuarioMongoDAO;

/*
 * Menu de console do CRUD de usuário no MongoDB, com mensagens claras para os
 * erros de validação, de chave repetida e de conexão.
 */
public class MainMongo {

	// Código que o MongoDB devolve quando o documento não passa no validador
	private static final int CODIGO_VALIDACAO = 121;

	public static void main(String[] args) {
		UsuarioMongoDAO dao;
		try {
			dao = new UsuarioMongoDAO();
		} catch (MongoException e) {
			System.out.println("Não foi possível conectar ao MongoDB: " + e.getMessage());
			MongoConexao.fechar();
			return;
		}
		int op;
		do {
			System.out.println("\n=== CRUD MongoDB - Usuário ===");
			System.out.println("1 - Inserir  2 - Listar  3 - Buscar por CPF  4 - Atualizar  5 - Excluir  0 - Sair");
			op = lerInt("Opção: ");
			try {
				switch (op) {
				case 1 -> {
					dao.inserir(lerNovoUsuario());
					System.out.println("Usuário inserido.");
				}
				case 2 -> dao.listar().forEach(System.out::println);
				case 3 -> {
					Usuario u = dao.buscarPorCpf(lerLong("CPF: "));
					System.out.println(u == null ? "Não encontrado." : u);
				}
				case 4 -> {
					Usuario u = dao.buscarPorCpf(lerLong("CPF do usuário a atualizar: "));
					if (u == null) {
						System.out.println("Não encontrado.");
					} else {
						editarUsuario(u);
						System.out.println(dao.atualizar(u) ? "Usuário atualizado." : "Nada foi alterado.");
					}
				}
				case 5 -> System.out.println(dao.excluir(lerLong("CPF a excluir: ")) ? "Usuário excluído." : "Não encontrado.");
				case 0 -> System.out.println("Até mais!");
				default -> System.out.println("Opção inválida.");
				}
			} catch (MongoWriteException e) {
				System.out.println(mensagemDeEscrita(e));
			} catch (MongoException e) {
				System.out.println("Erro no MongoDB: " + e.getMessage());
			}
		} while (op != 0);
		MongoConexao.fechar();
	}

	private static String mensagemDeEscrita(MongoWriteException e) {
		String detalhe = e.getError().getMessage();
		if (e.getError().getCategory() == ErrorCategory.DUPLICATE_KEY) {
			return detalhe.contains("login")
					? "Já existe um usuário com esse login."
					: "Já existe um usuário com esse CPF.";
		}
		if (e.getCode() == CODIGO_VALIDACAO) {
			return "Dados inválidos: confira o CPF (até 13 dígitos) e os tamanhos de nome (100), login (45) e senha (32).";
		}
		return "Erro ao gravar no MongoDB: " + detalhe;
	}
}
