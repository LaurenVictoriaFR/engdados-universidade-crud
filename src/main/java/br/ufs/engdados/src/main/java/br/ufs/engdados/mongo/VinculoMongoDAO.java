package br.ufs.engdados.mongo;

import static com.mongodb.client.model.Filters.eq;

import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import org.bson.Document;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.CreateCollectionOptions;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.ValidationOptions;

import br.ufs.engdados.config.MongoConexao;
import br.ufs.engdados.modelo.Vinculo;

// CRUD da coleção vinculo (MongoDB). Restrições do esquema relacional e como ficam aqui:
//  - PK idVinculo -> _id (inteiro, gerado por Sequencia)
//  - ENUM status  -> "enum" no validador
//  - FK mat_estudante -> coleção estudante (checada na aplicação, o MongoDB não tem FK)
//  - FK curso         -> coleção curso     (checada na aplicação)
public class VinculoMongoDAO {

	private static final String COLECAO = "vinculo";

	// Coleção de estudantes e o campo que guarda a matrícula. Se o colega que mapeou estudante usou
	// outro campo (ex.: "mat_estudante"), é só trocar a constante abaixo.
	private static final String COLECAO_ESTUDANTE = "estudante";
	private static final String CAMPO_MATRICULA = "_id";

	private final MongoDatabase banco = MongoConexao.getBanco();
	private final MongoCollection<Document> colecao;

	public VinculoMongoDAO() {
		criarColecaoSeNecessario();
		colecao = banco.getCollection(COLECAO);
	}

	private void criarColecaoSeNecessario() {
		if (banco.listCollectionNames().into(new ArrayList<>()).contains(COLECAO)) {
			return;
		}
		Document esquema = new Document("bsonType", "object")
				.append("required", List.of("_id"))
				.append("properties", new Document()
						.append("_id", new Document("bsonType", List.of("int", "long")))
						.append("mat_estudante", new Document("bsonType", List.of("string", "null")).append("maxLength", 7))
						.append("curso", new Document("bsonType", List.of("int", "long", "null")))
						.append("data_entrada", new Document("bsonType", List.of("date", "null")))
						.append("status", new Document("enum", Arrays.asList("Ativo", "Cancelada", "Formando", "Graduado", null)))
						.append("data_saida", new Document("bsonType", List.of("date", "null"))));
		banco.createCollection(COLECAO, new CreateCollectionOptions()
				.validationOptions(new ValidationOptions().validator(new Document("$jsonSchema", esquema))));
		banco.getCollection(COLECAO).createIndex(new Document("mat_estudante", 1));
		banco.getCollection(COLECAO).createIndex(new Document("curso", 1));
	}

	// CREATE: valida as referências, gera o próximo id e devolve o vínculo com o id preenchido
	public Vinculo inserir(Vinculo v) {
		validarReferencias(v);
		v.setId(Sequencia.proximo(banco, COLECAO, colecao));
		colecao.insertOne(paraDocumento(v));
		return v;
	}

	// READ (todos)
	public List<Vinculo> listar() {
		List<Vinculo> lista = new ArrayList<>();
		for (Document d : colecao.find().sort(Sorts.ascending("_id"))) {
			lista.add(paraVinculo(d));
		}
		return lista;
	}

	// READ (por id); retorna null se não existir
	public Vinculo buscarPorId(int id) {
		Document d = colecao.find(eq("_id", id)).first();
		return d == null ? null : paraVinculo(d);
	}

	// READ (vínculos de um estudante)
	public List<Vinculo> listarPorEstudante(String mat) {
		List<Vinculo> lista = new ArrayList<>();
		for (Document d : colecao.find(eq("mat_estudante", mat)).sort(Sorts.ascending("_id"))) {
			lista.add(paraVinculo(d));
		}
		return lista;
	}

	// UPDATE (identifica pelo id). Retorna true se o documento foi encontrado
	public boolean atualizar(Vinculo v) {
		validarReferencias(v);
		return colecao.replaceOne(eq("_id", v.getId()), paraDocumento(v)).getMatchedCount() > 0;
	}

	// DELETE (nenhuma outra coleção aponta para vínculo)
	public boolean excluir(int id) {
		return colecao.deleteOne(eq("_id", id)).getDeletedCount() > 0;
	}

	// Integridade referencial feita na aplicação: estudante e curso precisam existir (quando informados)
	private void validarReferencias(Vinculo v) {
		if (v.getMatEstudante() != null
				&& banco.getCollection(COLECAO_ESTUDANTE).countDocuments(eq(CAMPO_MATRICULA, v.getMatEstudante())) == 0) {
			throw new IllegalArgumentException("Estudante " + v.getMatEstudante() + " não existe na coleção estudante.");
		}
		if (v.getCurso() != null && banco.getCollection("curso").countDocuments(eq("_id", v.getCurso())) == 0) {
			throw new IllegalArgumentException("Curso " + v.getCurso() + " não existe na coleção curso.");
		}
	}

	private Document paraDocumento(Vinculo v) {
		return new Document("_id", v.getId())
				.append("mat_estudante", v.getMatEstudante())
				.append("curso", v.getCurso())
				.append("data_entrada", v.getDataEntrada() == null ? null
						: Date.from(v.getDataEntrada().atStartOfDay(ZoneOffset.UTC).toInstant()))
				.append("status", v.getStatus())
				.append("data_saida", v.getDataSaida() == null ? null
						: Date.from(v.getDataSaida().atStartOfDay(ZoneOffset.UTC).toInstant()));
	}

	private Vinculo paraVinculo(Document d) {
		Date entrada = d.getDate("data_entrada");
		Date saida = d.getDate("data_saida");
		Number curso = (Number) d.get("curso");
		return new Vinculo(
				((Number) d.get("_id")).intValue(),
				d.getString("mat_estudante"),
				curso == null ? null : curso.intValue(),
				entrada == null ? null : entrada.toInstant().atZone(ZoneOffset.UTC).toLocalDate(),
				d.getString("status"),
				saida == null ? null : saida.toInstant().atZone(ZoneOffset.UTC).toLocalDate());
	}
}
