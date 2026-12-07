package br.ufs.engdados.mongo;

import static com.mongodb.client.model.Filters.eq;

import org.bson.Document;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.FindOneAndUpdateOptions;
import com.mongodb.client.model.ReturnDocument;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.UpdateOptions;
import com.mongodb.client.model.Updates;

// Substitui o SERIAL do PostgreSQL: o MongoDB não gera ids sequenciais, então usamos a coleção "contadores".
// Cada documento é {_id: "<nome da coleção>", seq: <último id usado>}.
public class Sequencia {

	public static int proximo(MongoDatabase banco, String nome, MongoCollection<Document> colecao) {
		MongoCollection<Document> contadores = banco.getCollection("contadores");

		// garante que o contador nunca fique atrás do maior _id já gravado (ex.: dados carregados pelo script)
		Document maior = colecao.find().sort(Sorts.descending("_id")).first();
		int maiorId = maior == null ? 0 : ((Number) maior.get("_id")).intValue();
		contadores.updateOne(eq("_id", nome), Updates.max("seq", maiorId), new UpdateOptions().upsert(true));

		// $inc é atômico: duas execuções ao mesmo tempo nunca recebem o mesmo número
		Document c = contadores.findOneAndUpdate(eq("_id", nome), Updates.inc("seq", 1),
				new FindOneAndUpdateOptions().upsert(true).returnDocument(ReturnDocument.AFTER));
		return ((Number) c.get("seq")).intValue();
	}
}
