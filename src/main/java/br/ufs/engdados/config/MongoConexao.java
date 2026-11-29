package br.ufs.engdados.config;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

public class MongoConexao {

	private static MongoClient cliente;

	public static synchronized MongoDatabase getBanco() {
		if (cliente == null) {
			cliente = MongoClients.create(Conexao.propriedade("mongo.uri"));
		}
		return cliente.getDatabase(Conexao.propriedade("mongo.db"));
	}

	public static synchronized void fechar() {
		if (cliente != null) {
			cliente.close();
			cliente = null;
		}
	}
}
