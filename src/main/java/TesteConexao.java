import java.sql.*;

public class TesteConexao {

	public static void main(String[] args) {
		String url = "jdbc:postgresql://db-eng-dados.c0e6tcpbwfgw.us-east-1.rds.amazonaws.com:5432/postgres";
        String user = "professor";
        String senha = "professor";
        try (Connection conexao = DriverManager.getConnection(url, user, senha)){
        	Statement st = conexao.createStatement();
        	ResultSet resultSet = st.executeQuery("SELECT count(*) FROM universidade.usuario");
        	resultSet.next();
        	System.out.println(resultSet.getInt(1));
        }
        catch(SQLException e) {
        	e.printStackTrace();
        }
	}

}
