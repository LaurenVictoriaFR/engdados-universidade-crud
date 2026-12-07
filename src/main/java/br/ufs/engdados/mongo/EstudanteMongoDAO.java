package br.ufs.engdados.mongo;

import static com.mongodb.client.model.Filters.eq;

import java.util.ArrayList;
import java.util.List;

import org.bson.Document;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.CreateCollectionOptions;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.Updates;
import com.mongodb.client.model.ValidationOptions;

import br.ufs.engdados.config.MongoConexao;
import br.ufs.engdados.modelo.Estudante;

// CRUD da coleção estudante (MongoDB). O _id eh a mat_estudante (PK do relacional)
// O que o MongoDB nao faz sozinho (FK e SET NULL/CASCADE) eh feito aqui no codigo
public class EstudanteMongoDAO {

	private static final String COLECAO = "estudante";

	private final MongoDatabase banco = MongoConexao.getBanco();
	private final MongoCollection<Document> colecao;

	public EstudanteMongoDAO() {
		criarColecaoSeNecessario();
		colecao = banco.getCollection(COLECAO);
	}

	// Validacao de esquema (NOT NULL, tipos, tamanhos) e indice unico do cpf (uq_cpf)
	private void criarColecaoSeNecessario() {
		if (banco.listCollectionNames().into(new ArrayList<>()).contains(COLECAO)) {
			return;
		}
		Document esquema = new Document("bsonType", "object")
				.append("required", List.of("_id"))
				.append("properties", new Document()
						.append("_id", new Document("bsonType", "string").append("maxLength", 7))
						.append("cpf", new Document("bsonType", List.of("long", "null"))
								.append("minimum", 0L).append("maximum", 9999999999999L))
						.append("mc", new Document("bsonType", List.of("double", "null")))
						.append("ano_ingresso", new Document("bsonType", List.of("int", "null"))));
		banco.createCollection(COLECAO, new CreateCollectionOptions()
				.validationOptions(new ValidationOptions().validator(new Document("$jsonSchema", esquema))));
		// no relacional o UNIQUE aceita varios NULL, entao o indice só vale quando o cpf existe
		banco.getCollection(COLECAO).createIndex(new Document("cpf", 1),
				new IndexOptions().unique(true)
						.partialFilterExpression(new Document("cpf", new Document("$type", "long"))));
	}

	// CREATE
	public void inserir(Estudante e) {
		exigirUsuario(e.getCpf());
		colecao.insertOne(paraDocumento(e));
	}

	// READ (todos)
	public List<Estudante> listar() {
		List<Estudante> lista = new ArrayList<>();
		for (Document d : colecao.find().sort(Sorts.ascending("_id"))) {
			lista.add(paraEstudante(d));
		}
		return lista;
	}

	// READ (por matricula); retorna null se não existir
	public Estudante buscarPorMatricula(String mat) {
		Document d = colecao.find(eq("_id", mat)).first();
		return d == null ? null : paraEstudante(d);
	}

	// UPDATE (a matricula eh a chave, entao nao muda). Retorna true se achou o estudante
	public boolean atualizar(Estudante e) {
		exigirUsuario(e.getCpf());
		return colecao.replaceOne(eq("_id", e.getMatEstudante()), paraDocumento(e)).getMatchedCount() > 0;
	}

	// DELETE, repetindo o que as FKs do relacional faziam:
	// vinculo.mat_estudante -> SET NULL, cursa -> CASCADE
	// plano.mat_estudante eh NOT NULL, entao no relacional o SET NULL falha e a exclusao eh negada
	public boolean excluir(String mat) {
		if (colecao.find(eq("_id", mat)).first() == null) {
			return false;
		}
		if (banco.getCollection("plano").find(eq("mat_estudante", mat)).first() != null) {
			throw new IllegalStateException("O estudante tem plano cadastrado; remova o plano antes de excluir.");
		}
		colecao.deleteOne(eq("_id", mat));
		banco.getCollection("vinculo").updateMany(eq("mat_estudante", mat), Updates.set("mat_estudante", null));
		banco.getCollection("cursa").deleteMany(eq("mat_estudante", mat));
		return true;
	}

	// Quantos documentos de cursa o estudante tem (serve para mostrar o CASCADE)
	public int contarCursa(String mat) {
		return banco.getCollection("cursa").find(eq("mat_estudante", mat)).into(new ArrayList<>()).size();
	}

	// Integridade referencial: o cpf do estudante precisa existir em usuario
	private void exigirUsuario(Long cpf) {
		if (cpf != null && banco.getCollection("usuario").find(eq("_id", cpf)).first() == null) {
			throw new IllegalArgumentException("O CPF " + cpf + " não existe na coleção usuario.");
		}
	}

	private Document paraDocumento(Estudante e) {
		return new Document("_id", e.getMatEstudante())
				.append("cpf", e.getCpf())
				.append("mc", e.getMc())
				.append("ano_ingresso", e.getAnoIngresso());
	}

		private Estudante paraEstudante(Document d) {
		return new Estudante(d.getString("_id"), paraLong(d.get("cpf")),
				paraDouble(d.get("mc")), paraInteiro(d.get("ano_ingresso")));
	}

	private Long paraLong(Object v) {
		return v instanceof Number n ? n.longValue() : null;
	}

	private Double paraDouble(Object v) {
		return v instanceof Number n ? n.doubleValue() : null;
	}

	private Integer paraInteiro(Object v) {
		return v instanceof Number n ? n.intValue() : null;
	}
}
