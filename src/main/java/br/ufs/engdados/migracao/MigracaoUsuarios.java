package br.ufs.engdados.migracao;

import java.sql.SQLException;

import br.ufs.engdados.config.MongoConexao;
import br.ufs.engdados.modelo.Usuario;
import br.ufs.engdados.mongo.UsuarioMongoDAO;
import br.ufs.engdados.relacional.UsuarioDAO;

/*
 * Copia os usuários do PostgreSQL para a coleção usuario do MongoDB.
 * Quem já existe é atualizado, então pode ser executado mais de uma vez.
 */
public class MigracaoUsuarios {

	public static void main(String[] args) throws SQLException {
		UsuarioMongoDAO mongo = new UsuarioMongoDAO();
		int inseridos = 0;
		int atualizados = 0;
		for (Usuario u : new UsuarioDAO().listar()) {
			if (mongo.buscarPorCpf(u.getCpf()) == null) {
				mongo.inserir(u);
				inseridos++;
			} else {
				mongo.atualizar(u);
				atualizados++;
			}
		}
		System.out.println("Inseridos: " + inseridos + " | Atualizados: " + atualizados);
		MongoConexao.fechar();
	}
}
