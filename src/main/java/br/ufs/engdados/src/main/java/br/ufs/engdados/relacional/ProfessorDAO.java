package br.ufs.engdados.relacional;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import br.ufs.engdados.config.Conexao;
import br.ufs.engdados.modelo.Professor;
import br.ufs.engdados.modelo.TipoFormacao;
import br.ufs.engdados.modelo.TipoJornada;

// CRUD da tabela universidade.professor (PostgreSQL) com PreparedStatement.
// Pontos de atenção do esquema:
//  - formacao e tipo_jornada_trabalho são ENUMs do PostgreSQL: gravamos com cast (?::universidade.tipo_x)
//    e lemos como texto (coluna::text), convertendo para o enum Java.
//  - cpf é FK para usuario (o usuário precisa existir antes) e é UNIQUE.
//  - departamento é FK para departamento.cod_depto (ON DELETE/UPDATE SET NULL / CASCADE).
public class ProfessorDAO {

	// o nome vem do JOIN com usuario; LEFT JOIN porque cpf pode ser NULL
	private static final String SELECT = "SELECT p.mat_professor, p.cpf, u.nome, p.departamento, "
			+ "p.formacao::text AS formacao, p.data_admissao, p.tipo_jornada_trabalho::text AS jornada, p.salario "
			+ "FROM universidade.professor p LEFT JOIN universidade.usuario u ON u.cpf = p.cpf";

	// CREATE
	public void inserir(Professor p) throws SQLException {
		String sql = "INSERT INTO universidade.professor "
				+ "(mat_professor, cpf, departamento, formacao, data_admissao, tipo_jornada_trabalho, salario) "
				+ "VALUES (?, ?, ?, ?::universidade.tipo_formacao, ?, ?::universidade.tipo_jornada, ?)";
		try (Connection c = Conexao.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setString(1, p.getMatProfessor());
			preencherCampos(ps, 2, p);
			ps.executeUpdate();
		}
	}

	// READ (todos)
	public List<Professor> listar() throws SQLException {
		String sql = SELECT + " ORDER BY p.mat_professor";
		List<Professor> lista = new ArrayList<>();
		try (Connection c = Conexao.getConexao();
				Statement st = c.createStatement();
				ResultSet rs = st.executeQuery(sql)) {
			while (rs.next()) {
				lista.add(mapear(rs));
			}
		}
		return lista;
	}

	// READ (por matrícula); retorna null se não existir
	public Professor buscarPorMatricula(String mat) throws SQLException {
		String sql = SELECT + " WHERE p.mat_professor = ?";
		try (Connection c = Conexao.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setString(1, mat);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() ? mapear(rs) : null;
			}
		}
	}

	// UPDATE (identifica pela matrícula). Retorna true se alguma linha foi alterada
	public boolean atualizar(Professor p) throws SQLException {
		String sql = "UPDATE universidade.professor SET cpf = ?, departamento = ?, "
				+ "formacao = ?::universidade.tipo_formacao, data_admissao = ?, "
				+ "tipo_jornada_trabalho = ?::universidade.tipo_jornada, salario = ? WHERE mat_professor = ?";
		try (Connection c = Conexao.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
			preencherCampos(ps, 1, p);
			ps.setString(7, p.getMatProfessor());
			return ps.executeUpdate() > 0;
		}
	}

	// DELETE. Efeitos nas outras tabelas (definidos pelas FKs):
	//  leciona -> linhas do professor são apagadas (CASCADE)
	//  plano e departamento.chefe -> viram NULL (SET NULL)
	public boolean excluir(String mat) throws SQLException {
		String sql = "DELETE FROM universidade.professor WHERE mat_professor = ?";
		try (Connection c = Conexao.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setString(1, mat);
			return ps.executeUpdate() > 0;
		}
	}

	// Texto com o que a exclusão vai provocar nas tabelas ligadas (para mostrar antes de excluir)
	public String efeitosDaExclusao(String mat) throws SQLException {
		String sql = "SELECT "
				+ "(SELECT count(*) FROM universidade.leciona WHERE mat_professor = ?) AS leciona, "
				+ "(SELECT count(*) FROM universidade.plano WHERE mat_professor = ?) AS plano, "
				+ "(SELECT count(*) FROM universidade.departamento WHERE chefe = ?) AS chefia";
		try (Connection c = Conexao.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setString(1, mat);
			ps.setString(2, mat);
			ps.setString(3, mat);
			try (ResultSet rs = ps.executeQuery()) {
				rs.next();
				return String.format("leciona: %d linha(s) serão apagadas (CASCADE) | plano: %d linha(s) ficarão sem professor (SET NULL) "
						+ "| departamentos chefiados: %d (chefe ficará NULL)",
						rs.getInt("leciona"), rs.getInt("plano"), rs.getInt("chefia"));
			}
		}
	}

	// Códigos de departamento válidos (ajuda a escolher uma FK existente)
	public List<String> listarDepartamentos() throws SQLException {
		String sql = "SELECT cod_depto, nome FROM universidade.departamento ORDER BY cod_depto";
		List<String> lista = new ArrayList<>();
		try (Connection c = Conexao.getConexao();
				Statement st = c.createStatement();
				ResultSet rs = st.executeQuery(sql)) {
			while (rs.next()) {
				lista.add(rs.getString("cod_depto") + " - " + rs.getString("nome"));
			}
		}
		return lista;
	}

	// Preenche, a partir do índice inicial: cpf, departamento, formacao, data_admissao, jornada, salario
	private void preencherCampos(PreparedStatement ps, int i, Professor p) throws SQLException {
		if (p.getCpf() == null) {
			ps.setNull(i++, Types.BIGINT);
		} else {
			ps.setLong(i++, p.getCpf());
		}
		ps.setString(i++, p.getDepartamento());
		ps.setString(i++, p.getFormacao() == null ? null : p.getFormacao().getRotulo());
		ps.setDate(i++, p.getDataAdmissao() == null ? null : Date.valueOf(p.getDataAdmissao()));
		ps.setString(i++, p.getJornada() == null ? null : p.getJornada().getRotulo());
		if (p.getSalario() == null) {
			ps.setNull(i, Types.DOUBLE);
		} else {
			ps.setDouble(i, p.getSalario());
		}
	}

	private Professor mapear(ResultSet rs) throws SQLException {
		long cpf = rs.getLong("cpf");
		Long cpfOuNull = rs.wasNull() ? null : cpf;
		double salario = rs.getDouble("salario");
		Double salarioOuNull = rs.wasNull() ? null : salario;
		Date admissao = rs.getDate("data_admissao");
		return new Professor(
				rs.getString("mat_professor"),
				cpfOuNull,
				rs.getString("nome"),
				rs.getString("departamento"),
				TipoFormacao.deRotulo(rs.getString("formacao")),
				admissao == null ? null : admissao.toLocalDate(),
				TipoJornada.deRotulo(rs.getString("jornada")),
				salarioOuNull);
	}
}
