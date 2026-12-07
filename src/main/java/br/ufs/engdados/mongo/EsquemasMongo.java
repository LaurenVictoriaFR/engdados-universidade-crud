package br.ufs.engdados.mongo;

import java.util.ArrayList;
import java.util.List;

import org.bson.Document;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.CreateCollectionOptions;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.ValidationOptions;

// Cria as coleções do mapeamento (departamento, disciplina, semestre, turma, sala, horario, alocacao, cursa)
// com validacao de esquema (NOT NULL, domínio, CHECK) e indices unicos (PK, UNIQUE)
// leciona nao tem colecao: vira o array "professores" dentro de turma
public class EsquemasMongo {

	public static void criarColecoes(MongoDatabase banco) {
		List<String> existentes = banco.listCollectionNames().into(new ArrayList<>());
		if (!existentes.contains("departamento")) criarDepartamento(banco);
		if (!existentes.contains("disciplina")) criarDisciplina(banco);
		if (!existentes.contains("semestre")) criarSemestre(banco);
		if (!existentes.contains("turma")) criarTurma(banco);
		if (!existentes.contains("sala")) criarSala(banco);
		if (!existentes.contains("horario")) criarHorario(banco);
		if (!existentes.contains("alocacao")) criarAlocacao(banco);
		if (!existentes.contains("cursa")) criarCursa(banco);
	}

	private static void criarDepartamento(MongoDatabase banco) {
		// _id = cod_depto. CHECK orcamento > 0. chefe e referencia para professor
		Document props = new Document()
				.append("_id", texto(5))
				.append("nome", texto(50))
				.append("chefe", textoOuNulo(7))
				.append("orcamento", new Document("bsonType", List.of("double", "null"))
						.append("minimum", 0).append("exclusiveMinimum", true))
				.append("comissal", new Document("bsonType", List.of("double", "null")));
		criar(banco, "departamento", esquema(List.of("_id", "nome"), props));
	}

	private static void criarDisciplina(MongoDatabase banco) {
		// _id = cod_disc. CHECK 1 <= creditos < 12. pre_req e depto_responsavel sao referencias
		Document props = new Document()
				.append("_id", texto(8))
				.append("nome", texto(40))
				.append("pre_req", textoOuNulo(8))
				.append("creditos", new Document("bsonType", List.of("int", "null"))
						.append("minimum", 1).append("maximum", 11))
				.append("depto_responsavel", textoOuNulo(5));
		criar(banco, "disciplina", esquema(List.of("_id", "nome"), props));
	}

	private static void criarSemestre(MongoDatabase banco) {
		// PK composta (ano, semestre): indice unico. Mantive o nome data_fom do relacional
		Document props = new Document()
				.append("ano", smallint(false))
				.append("semestre", smallint(false))
				.append("data_inicio", new Document("bsonType", List.of("date", "null")))
				.append("data_fom", new Document("bsonType", List.of("date", "null")));
		criar(banco, "semestre", esquema(List.of("ano", "semestre"), props));
		MongoCollection<Document> c = banco.getCollection("semestre");
		c.createIndex(new Document("ano", 1).append("semestre", 1), new IndexOptions().unique(true));
	}

	private static void criarTurma(MongoDatabase banco) {
		// _id = id_turma. cod_disc referencia disciplina, (ano, semestre) referencia semestre
		// professores = leciona embutida (matriculas sem repetir, como a PK composta de leciona)
		Document props = new Document()
				.append("_id", new Document("bsonType", "int"))
				.append("cod_disc", texto(8))
				.append("numero", new Document("bsonType", List.of("int", "null")))
				.append("ano", smallint(true))
				.append("semestre", smallint(true))
				.append("professores", new Document("bsonType", "array").append("uniqueItems", true).append("items", texto(7)));
		criar(banco, "turma", esquema(List.of("_id", "cod_disc"), props));
		MongoCollection<Document> c = banco.getCollection("turma");
		// UNIQUE (cod_disc, numero, semestre, ano): no relacional so vale se nenhuma coluna for NULL
		Document todosPreenchidos = new Document("numero", new Document("$type", "int"))
				.append("ano", new Document("$type", "int"))
				.append("semestre", new Document("$type", "int"));
		c.createIndex(new Document("cod_disc", 1).append("numero", 1).append("semestre", 1).append("ano", 1),
				new IndexOptions().unique(true).partialFilterExpression(todosPreenchidos));
		c.createIndex(new Document("ano", 1).append("semestre", 1));
		c.createIndex(new Document("professores", 1));
	}

	private static void criarSala(MongoDatabase banco) {
		Document props = new Document()
				.append("_id", new Document("bsonType", "int"))
				.append("descricao", textoOuNulo(null));
		criar(banco, "sala", esquema(List.of("_id"), props));
	}

	private static void criarHorario(MongoDatabase banco) {
		Document props = new Document()
				.append("_id", new Document("bsonType", "int"))
				.append("dia", texto(15))
				.append("slot", smallint(false));
		criar(banco, "horario", esquema(List.of("_id", "dia", "slot"), props));
	}

	private static void criarAlocacao(MongoDatabase banco) {
		// PK (id_turma, id_horario) e UNIQUE (id_horario, id_sala): indices unicos
		Document props = new Document()
				.append("id_turma", new Document("bsonType", "int"))
				.append("id_horario", new Document("bsonType", "int"))
				.append("id_sala", new Document("bsonType", List.of("int", "null")));
		criar(banco, "alocacao", esquema(List.of("id_turma", "id_horario"), props));
		MongoCollection<Document> c = banco.getCollection("alocacao");
		c.createIndex(new Document("id_turma", 1).append("id_horario", 1), new IndexOptions().unique(true));
		c.createIndex(new Document("id_horario", 1).append("id_sala", 1),
				new IndexOptions().unique(true)
						.partialFilterExpression(new Document("id_sala", new Document("$type", "int"))));
	}

	private static void criarCursa(MongoDatabase banco) {
		// PK (mat_estudante, id_turma). As duas FKs sao ON DELETE CASCADE (feito no codigo)
		Document props = new Document()
				.append("mat_estudante", texto(7))
				.append("id_turma", new Document("bsonType", "int"))
				.append("nota", new Document("bsonType", List.of("double", "null")));
		criar(banco, "cursa", esquema(List.of("mat_estudante", "id_turma"), props));
		banco.getCollection("cursa").createIndex(new Document("mat_estudante", 1).append("id_turma", 1),
				new IndexOptions().unique(true));
		banco.getCollection("cursa").createIndex(new Document("id_turma", 1));
	}

	// ---------- auxiliares ----------

	private static void criar(MongoDatabase banco, String nome, Document esquema) {
		banco.createCollection(nome, new CreateCollectionOptions()
				.validationOptions(new ValidationOptions().validator(new Document("$jsonSchema", esquema))));
	}

	private static Document esquema(List<String> obrigatorios, Document propriedades) {
		return new Document("bsonType", "object").append("required", obrigatorios).append("properties", propriedades);
	}

	private static Document texto(int max) {
		return new Document("bsonType", "string").append("maxLength", max);
	}

	// max null = sem limite de tamanho (varchar sem tamanho)
	private static Document textoOuNulo(Integer max) {
		Document d = new Document("bsonType", List.of("string", "null"));
		return max == null ? d : d.append("maxLength", max);
	}

	// smallint do PostgreSQL: -32768 a 32767
	private static Document smallint(boolean aceitaNulo) {
		Object tipo = aceitaNulo ? List.of("int", "null") : "int";
		return new Document("bsonType", tipo).append("minimum", -32768).append("maximum", 32767);
	}
}
