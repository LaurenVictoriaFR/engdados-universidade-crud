package br.ufs.engdados.mongo;

import static com.mongodb.client.model.Filters.eq;

import java.util.ArrayList;
import java.util.Arrays;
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
import br.ufs.engdados.modelo.Curso;

// CRUD da coleção curso (MongoDB). Restrições do esquema relacional e como ficam aqui:
//  - PK idCurso            -> _id (inteiro, gerado por Sequencia)
//  - NOT NULL (nome, turno) -> "required" + tipo string no validador
//  - ENUMs (grau, turno, nivel) -> "enum" no validador
//  - UNIQUE(nome, turno, campus, nivel) -> índice único composto uq_curso
//    (atenção: no MongoDB dois documentos com campus null contam como iguais; no PostgreSQL NULLs são distintos)
//  - FK vinculo.curso (ON DELETE SET NULL) -> feita na aplicação, em excluir()
public class CursoMongoDAO {

	private static final String COLECAO = "curso";

	private final MongoDatabase banco = MongoConexao.getBanco();
	private final MongoCollection<Document> colecao;

	public CursoMongoDAO() {
		criarColecaoSeNecessario();
		colecao = banco.getCollection(COLECAO);
	}

	private void criarColecaoSeNecessario() {
		if (banco.listCollectionNames().into(new ArrayList<>()).contains(COLECAO)) {
			return;
		}
		Document esquema = new Document("bsonType", "object")
				.append("required", List.of("_id", "nome", "turno"))
				.append("properties", new Document()
						.append("_id", new Document("bsonType", List.of("int", "long")))
						.append("nome", new Document("bsonType", "string").append("maxLength", 100))
						.append("grau", new Document("enum", Arrays.asList("Bacharelado", "Licenciatura Plena", null)))
						.append("turno", new Document("enum", List.of("Matutino", "Vespertino", "Noturno", "Turno Indefinido")))
						.append("campus", new Document("bsonType", List.of("string", "null")).append("maxLength", 100))
						.append("nivel", new Document("enum", Arrays.asList("Graduação", "Mestrado", "Doutorado", "Lato", null))));
		banco.createCollection(COLECAO, new CreateCollectionOptions()
				.validationOptions(new ValidationOptions().validator(new Document("$jsonSchema", esquema))));
		banco.getCollection(COLECAO).createIndex(
				new Document("nome", 1).append("turno", 1).append("campus", 1).append("nivel", 1),
				new IndexOptions().unique(true).name("uq_curso"));
	}

	// CREATE: gera o próximo id e devolve o curso inserido (com o id preenchido)
	public Curso inserir(Curso c) {
		c.setId(Sequencia.proximo(banco, COLECAO, colecao));
		colecao.insertOne(paraDocumento(c));
		return c;
	}

	// READ (todos)
	public List<Curso> listar() {
		List<Curso> lista = new ArrayList<>();
		for (Document d : colecao.find().sort(Sorts.ascending("_id"))) {
			lista.add(paraCurso(d));
		}
		return lista;
	}

	// READ (por id); retorna null se não existir
	public Curso buscarPorId(int id) {
		Document d = colecao.find(eq("_id", id)).first();
		return d == null ? null : paraCurso(d);
	}

	public boolean existe(int id) {
		return colecao.countDocuments(eq("_id", id)) > 0;
	}

	// UPDATE (identifica pelo id). Retorna true se o documento foi encontrado
	public boolean atualizar(Curso c) {
		return colecao.replaceOne(eq("_id", c.getId()), paraDocumento(c)).getMatchedCount() > 0;
	}

	// Quantos vínculos apontam para o curso (mostra o efeito da exclusão)
	public long contarVinculos(int id) {
		return banco.getCollection("vinculo").countDocuments(eq("curso", id));
	}

	// DELETE. Imita o ON DELETE SET NULL do PostgreSQL: os vínculos do curso ficam com curso = null
	public boolean excluir(int id) {
		boolean removido = colecao.deleteOne(eq("_id", id)).getDeletedCount() > 0;
		if (removido) {
			banco.getCollection("vinculo").updateMany(eq("curso", id), Updates.set("curso", null));
		}
		return removido;
	}

	private Document paraDocumento(Curso c) {
		return new Document("_id", c.getId())
				.append("nome", c.getNome())
				.append("grau", c.getGrau())
				.append("turno", c.getTurno())
				.append("campus", c.getCampus())
				.append("nivel", c.getNivel());
	}

	private Curso paraCurso(Document d) {
		return new Curso(
				((Number) d.get("_id")).intValue(),
				d.getString("nome"),
				d.getString("grau"),
				d.getString("turno"),
				d.getString("campus"),
				d.getString("nivel"));
	}
}
