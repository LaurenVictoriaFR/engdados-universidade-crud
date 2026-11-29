package br.ufs.engdados;

import static br.ufs.engdados.util.Entrada.editarUsuario;
import static br.ufs.engdados.util.Entrada.lerInt;
import static br.ufs.engdados.util.Entrada.lerLong;
import static br.ufs.engdados.util.Entrada.lerNovoUsuario;

import com.mongodb.MongoException;

import br.ufs.engdados.config.MongoConexao;
import br.ufs.engdados.modelo.Usuario;
import br.ufs.engdados.mongo.UsuarioMongoDAO;

public class MainMongo {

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
			} catch (MongoException e) {
				System.out.println("Erro no MongoDB: " + e.getMessage());
			}
		} while (op != 0);
		MongoConexao.fechar();
	}
}
