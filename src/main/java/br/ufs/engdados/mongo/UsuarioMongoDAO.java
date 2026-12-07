package br.ufs.engdados.mongo;

import static com.mongodb.client.model.Filters.eq;

import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.bson.Document;
import org.bson.conversions.Bson;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.CreateCollectionOptions;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.Updates;
import com.mongodb.client.model.ValidationOptions;

import br.ufs.engdados.config.MongoConexao;
import br.ufs.engdados.modelo.Usuario;

/*
 * CRUD da coleção usuario no MongoDB. Cria a coleção com validador e índice
 * único de login e, ao excluir um usuário, anula o cpf em estudante e professor.
 */
public class UsuarioMongoDAO {

	private static final String COLECAO = "usuario";

	private final MongoDatabase banco = MongoConexao.getBanco();
	private final MongoCollection<Document> colecao;

	public UsuarioMongoDAO() {
		criarColecaoSeNecessario();
		colecao = banco.getCollection(COLECAO);
	}

	private void criarColecaoSeNecessario() {
		if (banco.listCollectionNames().into(new ArrayList<>()).contains(COLECAO)) {
			return;
		}
		// O validador faz o papel dos tipos, tamanhos e NOT NULL do relacional
		Document texto = new Document("bsonType", "string");
		Document listaTexto = new Document("bsonType", "array").append("items", texto);
		Document esquema = new Document("bsonType", "object")
				.append("required", List.of("_id", "nome"))
				.append("properties", new Document()
						.append("_id", new Document("bsonType", "long").append("minimum", 0L).append("maximum", 9999999999999L))
						.append("nome", new Document("bsonType", "string").append("maxLength", 100))
						.append("data_nascimento", new Document("bsonType", List.of("date", "null")))
						.append("email", listaTexto)
						.append("telefone", listaTexto)
						.append("login", new Document("bsonType", List.of("string", "null")).append("maxLength", 45))
						.append("senha", new Document("bsonType", List.of("string", "null")).append("maxLength", 32)));
		banco.createCollection(COLECAO, new CreateCollectionOptions()
				.validationOptions(new ValidationOptions().validator(new Document("$jsonSchema", esquema))));
		// Índice parcial: o login só precisa ser único quando preenchido
		banco.getCollection(COLECAO).createIndex(new Document("login", 1),
				new IndexOptions().unique(true)
						.partialFilterExpression(new Document("login", new Document("$type", "string"))));
	}

	public void inserir(Usuario u) {
		colecao.insertOne(paraDocumento(u));
	}

	public List<Usuario> listar() {
		List<Usuario> lista = new ArrayList<>();
		for (Document d : colecao.find().sort(Sorts.ascending("nome"))) {
			lista.add(paraUsuario(d));
		}
		return lista;
	}

	public Usuario buscarPorCpf(long cpf) {
		Document d = colecao.find(eq("_id", cpf)).first();
		return d == null ? null : paraUsuario(d);
	}

	public boolean atualizar(Usuario u) {
		return colecao.replaceOne(eq("_id", u.getCpf()), paraDocumento(u)).getMatchedCount() > 0;
	}

	// O MongoDB não tem chave estrangeira, então o ON DELETE SET NULL é feito aqui (sem transação)
	public boolean excluir(long cpf) {
		boolean removido = colecao.deleteOne(eq("_id", cpf)).getDeletedCount() > 0;
		if (removido) {
			Bson filtro = eq("cpf", cpf);
			Bson anular = Updates.set("cpf", null);
			banco.getCollection("estudante").updateMany(filtro, anular);
			banco.getCollection("professor").updateMany(filtro, anular);
		}
		return removido;
	}

	private Document paraDocumento(Usuario u) {
		return new Document("_id", u.getCpf())
				.append("nome", u.getNome())
				.append("data_nascimento", u.getDataNascimento() == null ? null
						: Date.from(u.getDataNascimento().atStartOfDay(ZoneOffset.UTC).toInstant()))
				.append("email", u.getEmails())
				.append("telefone", u.getTelefones())
				.append("login", u.getLogin())
				.append("senha", u.getSenha());
	}

	private Usuario paraUsuario(Document d) {
		Date nasc = d.getDate("data_nascimento");
		return new Usuario(
				d.getLong("_id"),
				d.getString("nome"),
				nasc == null ? null : nasc.toInstant().atZone(ZoneOffset.UTC).toLocalDate(),
				listaOuVazia(d, "email"),
				listaOuVazia(d, "telefone"),
				d.getString("login"),
				d.getString("senha"));
	}

	private List<String> listaOuVazia(Document d, String campo) {
		List<String> l = d.getList(campo, String.class);
		return l == null ? new ArrayList<>() : new ArrayList<>(l);
	}
}
