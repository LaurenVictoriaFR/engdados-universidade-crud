package br.ufs.engdados.relacional;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Array;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import br.ufs.engdados.config.Conexao;
import br.ufs.engdados.modelo.Usuario;

/*
 * CRUD da tabela universidade.usuario no PostgreSQL com PreparedStatement.
 * Também gera o hash MD5 da senha.
 */
public class UsuarioDAO {

	private static final String COLUNAS = "cpf, nome, data_nascimento, email, telefone, login, senha";

	// MD5 em hexadecimal (32 caracteres, cabe em senha VARCHAR(32)) 
	public static String hashSenha(String senha) {
		try {
			byte[] d = MessageDigest.getInstance("MD5").digest(senha.getBytes(StandardCharsets.UTF_8));
			return String.format("%032x", new BigInteger(1, d));
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException(e);
		}
	}

	// CREATE 
	public void inserir(Usuario u) throws SQLException {
		String sql = "INSERT INTO universidade.usuario (" + COLUNAS + ") VALUES (?, ?, ?, ?, ?, ?, ?)";
		try (Connection c = Conexao.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
			preencher(c, ps, u, false);
			ps.executeUpdate();
		}
	}

	//READ (todos) 
	public List<Usuario> listar() throws SQLException {
		String sql = "SELECT " + COLUNAS + " FROM universidade.usuario ORDER BY nome";
		List<Usuario> lista = new ArrayList<>();
		try (Connection c = Conexao.getConexao();
				Statement st = c.createStatement();
				ResultSet rs = st.executeQuery(sql)) {
			while (rs.next()) {
				lista.add(mapear(rs));
			}
		}
		return lista;
	}

	// READ (por CPF); retorna null se não existir 
	public Usuario buscarPorCpf(long cpf) throws SQLException {
		String sql = "SELECT " + COLUNAS + " FROM universidade.usuario WHERE cpf = ?";
		try (Connection c = Conexao.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setLong(1, cpf);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() ? mapear(rs) : null;
			}
		}
	}

	// UPDATE (identifica pelo CPF). Retorna true se alguma linha foi alterada 
	public boolean atualizar(Usuario u) throws SQLException {
		String sql = "UPDATE universidade.usuario SET nome = ?, data_nascimento = ?, email = ?, "
				+ "telefone = ?, login = ?, senha = ? WHERE cpf = ?";
		try (Connection c = Conexao.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
			preencher(c, ps, u, true);
			return ps.executeUpdate() > 0;
		}
	}

	// DELETE. Professor/estudante ligados ficam com cpf NULL (ON DELETE SET NULL). 
	public boolean excluir(long cpf) throws SQLException {
		String sql = "DELETE FROM universidade.usuario WHERE cpf = ?";
		try (Connection c = Conexao.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setLong(1, cpf);
			return ps.executeUpdate() > 0;
		}
	}

	// INSERT: cpf,nome,nasc,email,tel,login,senha | UPDATE: nome,nasc,email,tel,login,senha,cpf
	private void preencher(Connection c, PreparedStatement ps, Usuario u, boolean update) throws SQLException {
		int i = 1;
		if (!update) {
			ps.setLong(i++, u.getCpf());
		}
		ps.setString(i++, u.getNome());
		ps.setDate(i++, u.getDataNascimento() == null ? null : Date.valueOf(u.getDataNascimento()));
		ps.setArray(i++, c.createArrayOf("varchar", u.getEmails().toArray(new String[0])));
		ps.setArray(i++, c.createArrayOf("varchar", u.getTelefones().toArray(new String[0])));
		ps.setString(i++, u.getLogin());
		ps.setString(i++, u.getSenha());
		if (update) {
			ps.setLong(i, u.getCpf());
		}
	}

	private Usuario mapear(ResultSet rs) throws SQLException {
		Date nasc = rs.getDate("data_nascimento");
		return new Usuario(
				rs.getLong("cpf"),
				rs.getString("nome"),
				nasc == null ? null : nasc.toLocalDate(),
				paraLista(rs.getArray("email")),
				paraLista(rs.getArray("telefone")),
				rs.getString("login"),
				rs.getString("senha"));
	}

	// Converte o array do PostgreSQL (email e telefone) em lista
	private List<String> paraLista(Array a) throws SQLException {
		if (a == null) {
			return new ArrayList<>();
		}
		return new ArrayList<>(Arrays.asList((String[]) a.getArray()));
	}
}
