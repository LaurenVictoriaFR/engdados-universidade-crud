package br.ufs.engdados.migracao;

import static com.mongodb.client.model.Filters.and;
import static com.mongodb.client.model.Filters.eq;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.bson.Document;
import org.bson.conversions.Bson;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;

import br.ufs.engdados.config.Conexao;
import br.ufs.engdados.config.MongoConexao;
import br.ufs.engdados.modelo.Estudante;
import br.ufs.engdados.mongo.EsquemasMongo;
import br.ufs.engdados.mongo.EstudanteMongoDAO;

// Carga inicial: copia as tabelas do PostgreSQL (schema universidade) para o MongoDB
// Pode rodar mais de uma vez: o que ja existe eh atualizado, nao duplicado
// Rode antes a MigracaoUsuarios (estudante precisa que o usuario ja esteja no MongoDB)
public class MigracaoUniversidade {

	public static void main(String[] args) throws SQLException {
		MongoDatabase banco = MongoConexao.getBanco();
		EsquemasMongo.criarColecoes(banco);
		EstudanteMongoDAO estudanteDAO = new EstudanteMongoDAO();

		try (Connection c = Conexao.getConexao()) {
			migrarDepartamento(c, banco);
			migrarDisciplina(c, banco);
			migrarSemestre(c, banco);
			migrarTurma(c, banco);
			migrarSala(c, banco);
			migrarHorario(c, banco);
			migrarAlocacao(c, banco);
			migrarCursa(c, banco);
			migrarEstudante(c, estudanteDAO);
			conferir(c, banco);
		}
		MongoConexao.fechar();
	}

	private static void migrarDepartamento(Connection c, MongoDatabase banco) throws SQLException {
		MongoCollection<Document> col = banco.getCollection("departamento");
		try (Statement st = c.createStatement();
				ResultSet rs = st.executeQuery("SELECT cod_depto, nome, chefe, orcamento, comissal FROM universidade.departamento")) {
			while (rs.next()) {
				String id = rs.getString("cod_depto");
				Document d = new Document("_id", id)
						.append("nome", rs.getString("nome"))
						.append("chefe", rs.getString("chefe"))
						.append("orcamento", real(rs, "orcamento"))
						.append("comissal", duplo(rs, "comissal"));
				salvar(col, eq("_id", id), d);
			}
		}
	}

	private static void migrarDisciplina(Connection c, MongoDatabase banco) throws SQLException {
		MongoCollection<Document> col = banco.getCollection("disciplina");
		try (Statement st = c.createStatement();
				ResultSet rs = st.executeQuery("SELECT cod_disc, nome, pre_req, creditos, depto_responsavel FROM universidade.disciplina")) {
			while (rs.next()) {
				String id = rs.getString("cod_disc");
				Document d = new Document("_id", id)
						.append("nome", rs.getString("nome"))
						.append("pre_req", rs.getString("pre_req"))
						.append("creditos", inteiro(rs, "creditos"))
						.append("depto_responsavel", rs.getString("depto_responsavel"));
				salvar(col, eq("_id", id), d);
			}
		}
	}

	private static void migrarSemestre(Connection c, MongoDatabase banco) throws SQLException {
		MongoCollection<Document> col = banco.getCollection("semestre");
		try (Statement st = c.createStatement();
				ResultSet rs = st.executeQuery("SELECT ano, semestre, data_inicio, data_fom FROM universidade.semestre")) {
			while (rs.next()) {
				int ano = rs.getInt("ano");
				int semestre = rs.getInt("semestre");
				Document d = new Document("ano", ano)
						.append("semestre", semestre)
						.append("data_inicio", data(rs, "data_inicio"))
						.append("data_fom", data(rs, "data_fom"));
				salvar(col, and(eq("ano", ano), eq("semestre", semestre)), d);
			}
		}
	}

	// leciona vira o array "professores" dentro de cada turma
	private static void migrarTurma(Connection c, MongoDatabase banco) throws SQLException {
		Map<Integer, List<String>> professores = new LinkedHashMap<>();
		try (Statement st = c.createStatement();
				ResultSet rs = st.executeQuery("SELECT id_turma, mat_professor FROM universidade.leciona ORDER BY id_turma, mat_professor")) {
			while (rs.next()) {
				professores.computeIfAbsent(rs.getInt("id_turma"), k -> new ArrayList<>()).add(rs.getString("mat_professor"));
			}
		}
		MongoCollection<Document> col = banco.getCollection("turma");
		try (Statement st = c.createStatement();
				ResultSet rs = st.executeQuery("SELECT id_turma, cod_disc, numero, ano, semestre FROM universidade.turma")) {
			while (rs.next()) {
				int id = rs.getInt("id_turma");
				Document d = new Document("_id", id)
						.append("cod_disc", rs.getString("cod_disc"))
						.append("numero", inteiro(rs, "numero"))
						.append("ano", inteiro(rs, "ano"))
						.append("semestre", inteiro(rs, "semestre"))
						.append("professores", professores.getOrDefault(id, new ArrayList<>()));
				salvar(col, eq("_id", id), d);
			}
		}
	}

	private static void migrarSala(Connection c, MongoDatabase banco) throws SQLException {
		MongoCollection<Document> col = banco.getCollection("sala");
		try (Statement st = c.createStatement();
				ResultSet rs = st.executeQuery("SELECT id_sala, descricao FROM universidade.sala")) {
			while (rs.next()) {
				int id = rs.getInt("id_sala");
				salvar(col, eq("_id", id), new Document("_id", id).append("descricao", rs.getString("descricao")));
			}
		}
	}

	private static void migrarHorario(Connection c, MongoDatabase banco) throws SQLException {
		MongoCollection<Document> col = banco.getCollection("horario");
		try (Statement st = c.createStatement();
				ResultSet rs = st.executeQuery("SELECT id_horario, dia, slot FROM universidade.horario")) {
			while (rs.next()) {
				int id = rs.getInt("id_horario");
				Document d = new Document("_id", id)
						.append("dia", rs.getString("dia"))
						.append("slot", rs.getInt("slot"));
				salvar(col, eq("_id", id), d);
			}
		}
	}

	private static void migrarAlocacao(Connection c, MongoDatabase banco) throws SQLException {
		MongoCollection<Document> col = banco.getCollection("alocacao");
		try (Statement st = c.createStatement();
				ResultSet rs = st.executeQuery("SELECT id_turma, id_horario, id_sala FROM universidade.alocacao")) {
			while (rs.next()) {
				int turma = rs.getInt("id_turma");
				int horario = rs.getInt("id_horario");
				Document d = new Document("id_turma", turma)
						.append("id_horario", horario)
						.append("id_sala", inteiro(rs, "id_sala"));
				salvar(col, and(eq("id_turma", turma), eq("id_horario", horario)), d);
			}
		}
	}

	private static void migrarCursa(Connection c, MongoDatabase banco) throws SQLException {
		MongoCollection<Document> col = banco.getCollection("cursa");
		try (Statement st = c.createStatement();
				ResultSet rs = st.executeQuery("SELECT mat_estudante, id_turma, nota FROM universidade.cursa")) {
			while (rs.next()) {
				String mat = rs.getString("mat_estudante");
				int turma = rs.getInt("id_turma");
				Document d = new Document("mat_estudante", mat)
						.append("id_turma", turma)
						.append("nota", real(rs, "nota"));
				salvar(col, and(eq("mat_estudante", mat), eq("id_turma", turma)), d);
			}
		}
	}

	private static void migrarEstudante(Connection c, EstudanteMongoDAO dao) throws SQLException {
		try (Statement st = c.createStatement();
				ResultSet rs = st.executeQuery("SELECT mat_estudante, cpf, mc, ano_ingresso FROM universidade.estudante")) {
			while (rs.next()) {
				long cpf = rs.getLong("cpf");
				Long cpfOuNulo = rs.wasNull() ? null : cpf;
				double mc = rs.getDouble("mc");
				Double mcOuNulo = rs.wasNull() ? null : mc;
				Estudante e = new Estudante(rs.getString("mat_estudante"), cpfOuNulo, mcOuNulo, inteiro(rs, "ano_ingresso"));
				if (dao.buscarPorMatricula(e.getMatEstudante()) == null) {
					dao.inserir(e);
				} else {
					dao.atualizar(e);
				}
			}
		}
	}

	// Compara a quantidade de linhas do relacional com a de documentos do MongoDB
	private static void conferir(Connection c, MongoDatabase banco) throws SQLException {
		System.out.println("\nTabela / coleção     | Relacional | MongoDB | Confere");
		String[] tabelas = { "departamento", "disciplina", "semestre", "turma", "sala", "horario", "alocacao", "cursa", "estudante" };
		for (String t : tabelas) {
			linha(t, contarLinhas(c, t), contarDocumentos(banco, t));
		}
		// leciona: cada professor dentro de turma.professores eh uma linha de leciona
		long embutidos = 0;
		for (Document d : banco.getCollection("turma").find()) {
			List<?> lista = d.get("professores", List.class);
			embutidos += lista == null ? 0 : lista.size();
		}
		linha("leciona (em turma)", contarLinhas(c, "leciona"), embutidos);
	}

	private static void linha(String nome, long relacional, long mongo) {
		System.out.printf("%-20s | %10d | %7d | %s%n", nome, relacional, mongo, relacional == mongo ? "sim" : "NAO");
	}

	private static long contarLinhas(Connection c, String tabela) throws SQLException {
		try (Statement st = c.createStatement();
				ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM universidade." + tabela)) {
			rs.next();
			return rs.getLong(1);
		}
	}

	private static long contarDocumentos(MongoDatabase banco, String colecao) {
		return ((Number) banco.runCommand(new Document("count", colecao)).get("n")).longValue();
	}

	// Atualiza o documento se já existe, senão insere
	private static void salvar(MongoCollection<Document> col, Bson filtro, Document d) {
		if (col.replaceOne(filtro, d).getMatchedCount() == 0) {
			col.insertOne(d);
		}
	}

	// ---------- leitura de colunas que aceitam NULL ----------

	private static Integer inteiro(ResultSet rs, String coluna) throws SQLException {
		int v = rs.getInt(coluna);
		return rs.wasNull() ? null : v;
	}

	private static Double duplo(ResultSet rs, String coluna) throws SQLException {
		double v = rs.getDouble(coluna);
		return rs.wasNull() ? null : v;
	}

	// coluna real (float4): passa pelo texto para não aparecer 7.5000001
	private static Double real(ResultSet rs, String coluna) throws SQLException {
		float v = rs.getFloat(coluna);
		return rs.wasNull() ? null : Double.valueOf(Float.toString(v));
	}

	private static Date data(ResultSet rs, String coluna) throws SQLException {
		LocalDate d = rs.getObject(coluna, LocalDate.class);
		return d == null ? null : Date.from(d.atStartOfDay(ZoneOffset.UTC).toInstant());
	}
}
