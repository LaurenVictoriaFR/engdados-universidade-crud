package br.ufs.engdados.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/*
 * Lê o arquivo db.properties da raiz do projeto e abre conexões com o
 * PostgreSQL (RDS).
 */
public class Conexao {

	private static final Properties PROPS = carregar();

	private static Properties carregar() {
		Properties p = new Properties();
		try (FileInputStream in = new FileInputStream("db.properties")) {
			p.load(in);
		} catch (IOException e) {
			throw new IllegalStateException(
					"db.properties não encontrado na raiz do projeto (copie db.properties.example)", e);
		}
		return p;
	}

	public static String propriedade(String chave) {
		return PROPS.getProperty(chave);
	}

	public static Connection getConexao() throws SQLException {
		return DriverManager.getConnection(
				PROPS.getProperty("db.url"),
				PROPS.getProperty("db.user"),
				PROPS.getProperty("db.password"));
	}
}
