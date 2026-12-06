package br.ufs.engdados.relacional;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import br.ufs.engdados.config.Conexao;
import br.ufs.engdados.modelo.Turma;

// CRUD da tabela universidade.turma (PostgreSQL) com PreparedStatement
public class TurmaDAO {

	private static final String COLUNAS = "id_turma, cod_disc, numero, ano, semestre";

	// CREATE. O id_turma eh gerado pelo banco (seq_turma); retorna o id novo
	public int inserir(Turma t) throws SQLException {
		String sql = "INSERT INTO universidade.turma (cod_disc, numero, ano, semestre) "
				+ "VALUES (?, ?, ?, ?) RETURNING id_turma";
		try (Connection c = Conexao.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
			preencher(ps, t);
			try (ResultSet rs = ps.executeQuery()) {
				rs.next();
				return rs.getInt(1);
			}
		}
	}

	// READ (todas)
	public List<Turma> listar() throws SQLException {
		String sql = "SELECT " + COLUNAS + " FROM universidade.turma ORDER BY id_turma";
		List<Turma> lista = new ArrayList<>();
		try (Connection c = Conexao.getConexao();
				Statement st = c.createStatement();
				ResultSet rs = st.executeQuery(sql)) {
			while (rs.next()) {
				lista.add(mapear(rs));
			}
		}
		return lista;
	}

	// READ (por id); retorna null se nao existir
	public Turma buscarPorId(int idTurma) throws SQLException {
		String sql = "SELECT " + COLUNAS + " FROM universidade.turma WHERE id_turma = ?";
		try (Connection c = Conexao.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setInt(1, idTurma);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() ? mapear(rs) : null;
			}
		}
	}

	// UPDATE (identifica pelo id_turma). Retorna true se alguma linha foi alterada
	public boolean atualizar(Turma t) throws SQLException {
		String sql = "UPDATE universidade.turma SET cod_disc = ?, numero = ?, ano = ?, semestre = ? "
				+ "WHERE id_turma = ?";
		try (Connection c = Conexao.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
			preencher(ps, t);
			ps.setInt(5, t.getIdTurma());
			return ps.executeUpdate() > 0;
		}
	}

	// DELETE. As linhas de leciona dessa turma saem junto (ON DELETE CASCADE)
	public boolean excluir(int idTurma) throws SQLException {
		String sql = "DELETE FROM universidade.turma WHERE id_turma = ?";
		try (Connection c = Conexao.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setInt(1, idTurma);
			return ps.executeUpdate() > 0;
		}
	}

	// cod_disc, numero, ano, semestre (numero, ano e semestre aceitam NULL; ano e semestre são smallint)
	private void preencher(PreparedStatement ps, Turma t) throws SQLException {
		ps.setString(1, t.getCodDisc());
		if (t.getNumero() == null) {
			ps.setNull(2, Types.INTEGER);
		} else {
			ps.setInt(2, t.getNumero());
		}
		if (t.getAno() == null) {
			ps.setNull(3, Types.SMALLINT);
		} else {
			ps.setShort(3, t.getAno().shortValue());
		}
		if (t.getSemestre() == null) {
			ps.setNull(4, Types.SMALLINT);
		} else {
			ps.setShort(4, t.getSemestre().shortValue());
		}
	}

	private Integer inteiroOuNull(ResultSet rs, String coluna) throws SQLException {
		int v = rs.getInt(coluna);
		return rs.wasNull() ? null : v;
	}

	private Turma mapear(ResultSet rs) throws SQLException {
		return new Turma(
				rs.getInt("id_turma"),
				rs.getString("cod_disc"),
				inteiroOuNull(rs, "numero"),
				inteiroOuNull(rs, "ano"),
				inteiroOuNull(rs, "semestre"));
	}
}
