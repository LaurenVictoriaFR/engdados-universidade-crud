package br.ufs.engdados.mongo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.bson.Document;

import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.CreateCollectionOptions;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.ValidationOptions;

/*
 * Cria as coleções estudante, professor e cursa no MongoDB, com os validadores
 * de tipo e domínio e os índices únicos de cpf.
 */
public class EsquemasAcademicos {

	public static void criarSeNecessario(MongoDatabase banco) {
		List<String> existentes = banco.listCollectionNames().into(new ArrayList<>());
		if (!existentes.contains("estudante")) {
			criar(banco, "estudante", List.of("_id"), new Document()
					.append("_id", matricula())
					.append("cpf", cpf())
					.append("mc", new Document("bsonType", List.of("int", "null")).append("minimum", -99).append("maximum", 99))
					.append("ano_ingresso", opcional("int")));
			criarCpfUnico(banco, "estudante");
		}
		if (!existentes.contains("professor")) {
			criar(banco, "professor", List.of("_id"), new Document()
					.append("_id", matricula())
					.append("cpf", cpf())
					.append("departamento", new Document("bsonType", List.of("string", "null")).append("maxLength", 5))
					.append("formacao", enumeracao("Graduação", "Especialização", "Mestrado", "Doutorado"))
					.append("data_admissao", opcional("date"))
					.append("tipo_jornada_trabalho", enumeracao("20h", "40h", "DE"))
					.append("salario", opcional("double")));
			criarCpfUnico(banco, "professor");
		}
		if (!existentes.contains("cursa")) {
			// A chave primária composta de cursa vira um _id com os dois campos
			Document chave = new Document("bsonType", "object")
					.append("required", List.of("mat_estudante", "id_turma"))
					.append("additionalProperties", false)
					.append("properties", new Document()
							.append("mat_estudante", matricula())
							.append("id_turma", new Document("bsonType", "int")));
			criar(banco, "cursa", List.of("_id"), new Document()
					.append("_id", chave)
					.append("nota", opcional("double")));
		}
	}

	private static void criar(MongoDatabase banco, String colecao, List<String> obrigatorios, Document propriedades) {
		Document esquema = new Document("bsonType", "object")
				.append("required", obrigatorios)
				.append("properties", propriedades);
		banco.createCollection(colecao, new CreateCollectionOptions()
				.validationOptions(new ValidationOptions().validator(new Document("$jsonSchema", esquema))));
	}

	// Parcial para permitir vários documentos com cpf nulo
	private static void criarCpfUnico(MongoDatabase banco, String colecao) {
		banco.getCollection(colecao).createIndex(new Document("cpf", 1),
				new IndexOptions().unique(true)
						.partialFilterExpression(new Document("cpf", new Document("$type", "long"))));
	}

	private static Document matricula() {
		return new Document("bsonType", "string").append("maxLength", 7);
	}

	private static Document cpf() {
		return new Document("bsonType", List.of("long", "null")).append("minimum", 0L).append("maximum", 9999999999999L);
	}

	private static Document opcional(String tipo) {
		return new Document("bsonType", List.of(tipo, "null"));
	}

	// Substitui os tipos ENUM do PostgreSQL e também aceita null
	private static Document enumeracao(String... valores) {
		List<String> aceitos = new ArrayList<>(Arrays.asList(valores));
		aceitos.add(null);
		return new Document("enum", aceitos);
	}
}
