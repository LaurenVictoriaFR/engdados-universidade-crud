package br.ufs.engdados.migracao;

import static com.mongodb.client.model.Filters.eq;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.ZoneOffset;
import java.util.Date;

import org.bson.Document;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.ReplaceOptions;

import br.ufs.engdados.config.Conexao;
import br.ufs.engdados.config.MongoConexao;
import br.ufs.engdados.mongo.EsquemasAcademicos;

/*
 * Copia a tabela professor do PostgreSQL para o MongoDB.
 * Quem já existe é substituído, então pode ser executado mais de uma vez.
 */
public class MigracaoAcademica {

	// Cada tabela informa como transformar uma linha em um documento
	private interface Conversor {
		Document converter(ResultSet rs) throws SQLException;
	}

	public static void main(String[] args) throws SQLException {
		MongoDatabase banco = MongoConexao.getBanco();
		EsquemasAcademicos.criarSeNecessario(banco);

		try (Connection c = Conexao.getConexao()) {
			migrar(c, banco, "professor",
					"SELECT mat_professor, cpf, departamento, formacao, data_admissao, tipo_jornada_trabalho, salario "
							+ "FROM universidade.professor",
					rs -> new Document("_id", rs.getString("mat_professor"))
							.append("cpf", longo(rs, "cpf"))
							.append("departamento", rs.getString("departamento"))
							.append("formacao", rs.getString("formacao"))
							.append("data_admissao", data(rs, "data_admissao"))
							.append("tipo_jornada_trabalho", rs.getString("tipo_jornada_trabalho"))
							.append("salario", decimal(rs, "salario")));
		} finally {
			MongoConexao.fechar();
		}
	}

	private static void migrar(Connection c, MongoDatabase banco, String nome, String sql, Conversor conversor)
			throws SQLException {
		MongoCollection<Document> colecao = banco.getCollection(nome);
		int lidos = 0;
		try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
			while (rs.next()) {
				Document d = conversor.converter(rs);
				// Upsert: insere se o _id não existe, substitui se já existe
				colecao.replaceOne(eq("_id", d.get("_id")), d, new ReplaceOptions().upsert(true));
				lidos++;
			}
		}
		System.out.println(nome + ": " + lidos + " no PostgreSQL | " + colecao.countDocuments() + " no MongoDB");
	}

	private static Long longo(ResultSet rs, String coluna) throws SQLException {
		BigDecimal v = rs.getBigDecimal(coluna);
		return v == null ? null : v.longValueExact();
	}

	private static Double decimal(ResultSet rs, String coluna) throws SQLException {
		String v = rs.getString(coluna);
		return v == null ? null : Double.valueOf(v);
	}

	private static Date data(ResultSet rs, String coluna) throws SQLException {
		java.sql.Date v = rs.getDate(coluna);
		return v == null ? null : Date.from(v.toLocalDate().atStartOfDay(ZoneOffset.UTC).toInstant());
	}
}
