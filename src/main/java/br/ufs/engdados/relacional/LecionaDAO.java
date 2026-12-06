package br.ufs.engdados.relacional;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import br.ufs.engdados.config.Conexao;
import br.ufs.engdados.modelo.Leciona;

// CRUD da tabela universidade.leciona (PostgreSQL) com PreparedStatement
// PK composta (id_turma, mat_professor); as duas FKs sao ON DELETE/UPDATE CASCADE
public class LecionaDAO {

	private static final String COLUNAS = "id_turma, mat_professor";

	// CREATE
	public void inserir(Leciona l) throws SQLException {
		String sql = "INSERT INTO universidade.leciona (" + COLUNAS + ") VALUES (?, ?)";
		try (Connection c = Conexao.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setInt(1, l.getIdTurma());
			ps.setString(2, l.getMatProfessor());
			ps.executeUpdate();
		}
	}

	// READ (todas)
	public List<Leciona> listar() throws SQLException {
		String sql = "SELECT " + COLUNAS + " FROM universidade.leciona ORDER BY id_turma, mat_professor";
		List<Leciona> lista = new ArrayList<>();
		try (Connection c = Conexao.getConexao(); PreparedStatement ps = c.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				lista.add(mapear(rs));
			}
		}
		return lista;
	}

	// READ (professores de uma turma)
	public List<Leciona> listarPorTurma(int idTurma) throws SQLException {
		String sql = "SELECT " + COLUNAS + " FROM universidade.leciona WHERE id_turma = ? ORDER BY mat_professor";
		List<Leciona> lista = new ArrayList<>();
		try (Connection c = Conexao.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setInt(1, idTurma);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					lista.add(mapear(rs));
				}
			}
		}
		return lista;
	}

	// READ (turmas de um professor)
	public List<Leciona> listarPorProfessor(String matProfessor) throws SQLException {
		String sql = "SELECT " + COLUNAS + " FROM universidade.leciona WHERE mat_professor = ? ORDER BY id_turma";
		List<Leciona> lista = new ArrayList<>();
		try (Connection c = Conexao.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setString(1, matProfessor);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					lista.add(mapear(rs));
				}
			}
		}
		return lista;
	}

	// Quantas linhas de leciona a turma tem (serve para mostrar o efeito do CASCADE)
	public int contarPorTurma(int idTurma) throws SQLException {
		return listarPorTurma(idTurma).size();
	}

	// UPDATE: troca o professor da turma (a PK eh composta, então o que muda eh a matrícula)
	public boolean trocarProfessor(int idTurma, String matAtual, String matNova) throws SQLException {
		String sql = "UPDATE universidade.leciona SET mat_professor = ? WHERE id_turma = ? AND mat_professor = ?";
		try (Connection c = Conexao.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setString(1, matNova);
			ps.setInt(2, idTurma);
			ps.setString(3, matAtual);
			return ps.executeUpdate() > 0;
		}
	}

	// DELETE de um par (turma, professor)
	public boolean excluir(int idTurma, String matProfessor) throws SQLException {
		String sql = "DELETE FROM universidade.leciona WHERE id_turma = ? AND mat_professor = ?";
		try (Connection c = Conexao.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setInt(1, idTurma);
			ps.setString(2, matProfessor);
			return ps.executeUpdate() > 0;
		}
	}

	private Leciona mapear(ResultSet rs) throws SQLException {
		return new Leciona(rs.getInt("id_turma"), rs.getString("mat_professor"));
	}
}
