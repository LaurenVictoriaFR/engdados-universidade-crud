package br.ufs.engdados;

import static br.ufs.engdados.util.Entrada.lerData;
import static br.ufs.engdados.util.Entrada.lerInt;
import static br.ufs.engdados.util.Entrada.lerTexto;

import java.sql.SQLException;
import java.util.function.Function;

import org.postgresql.util.PSQLException;

import br.ufs.engdados.modelo.Professor;
import br.ufs.engdados.modelo.TipoFormacao;
import br.ufs.engdados.modelo.TipoJornada;
import br.ufs.engdados.relacional.ProfessorDAO;

// Menu do CRUD relacional de professor (Parte 1)
public class MainProfessor {

	private static final ProfessorDAO dao = new ProfessorDAO();

	public static void main(String[] args) {
		int op;
		do {
			System.out.println("\n=== CRUD Relacional - Professor ===");
			System.out.println("1 - Inserir  2 - Listar  3 - Buscar por matrícula  4 - Atualizar  5 - Excluir  0 - Sair");
			op = lerInt("Opção: ");
			try {
				switch (op) {
				case 1 -> inserir();
				case 2 -> dao.listar().forEach(System.out::println);
				case 3 -> buscar();
				case 4 -> atualizar();
				case 5 -> excluir();
				case 0 -> System.out.println("Até mais!");
				default -> System.out.println("Opção inválida.");
				}
			} catch (SQLException e) {
				System.out.println(mensagemDeErro(e));
			}
		} while (op != 0);
	}

	// Traduz o erro do PostgreSQL (SQLState + nome da constraint) para uma mensagem clara
	private static String mensagemDeErro(SQLException e) {
		String estado = e.getSQLState() == null ? "" : e.getSQLState();
		String restricao = "";
		if (e instanceof PSQLException p && p.getServerErrorMessage() != null
				&& p.getServerErrorMessage().getConstraint() != null) {
			restricao = p.getServerErrorMessage().getConstraint();
		}
		return switch (estado) {
		case "23505" -> restricao.equals("pk_professor")
				? "Já existe um professor com essa matrícula."
				: "Esse CPF já pertence a outro professor.";
		case "23503" -> restricao.equals("fk_alocacao")
				? "Departamento inexistente: use um código que exista na tabela departamento."
				: "CPF não cadastrado: crie o usuário (tabela usuario) antes de criar o professor.";
		case "22003" -> "Dados inválidos: o CPF deve ter até 13 dígitos.";
		case "22001" -> "Dados inválidos: matrícula aceita até 7 caracteres e departamento até 5.";
		case "23502" -> "Dados inválidos: há um campo obrigatório vazio.";
		default -> estado.startsWith("08")
				? "Não foi possível conectar ao banco: " + e.getMessage()
				: "Erro no banco: " + e.getMessage();
		};
	}

	private static void inserir() throws SQLException {
		System.out.println("Departamentos existentes:");
		dao.listarDepartamentos().forEach(d -> System.out.println("  " + d));
		Professor p = new Professor();
		p.setMatProfessor(lerObrigatorio("Matrícula (até 7 caracteres): "));
		preencher(p);
		dao.inserir(p);
		System.out.println("Professor inserido.");
	}

	private static void buscar() throws SQLException {
		Professor p = dao.buscarPorMatricula(lerTexto("Matrícula: "));
		System.out.println(p == null ? "Não encontrado." : p);
	}

	private static void atualizar() throws SQLException {
		Professor p = dao.buscarPorMatricula(lerTexto("Matrícula do professor a atualizar: "));
		if (p == null) {
			System.out.println("Não encontrado.");
			return;
		}
		System.out.println("Atual: " + p + "\n(Enter mantém o valor atual)");
		preencher(p);
		System.out.println(dao.atualizar(p) ? "Professor atualizado." : "Nada foi alterado.");
	}

	private static void excluir() throws SQLException {
		String mat = lerTexto("Matrícula a excluir: ");
		if (dao.buscarPorMatricula(mat) == null) {
			System.out.println("Não encontrado.");
			return;
		}
		System.out.println("Efeito da exclusão: " + dao.efeitosDaExclusao(mat));
		if (lerTexto("Confirma a exclusão? (s/N): ").equalsIgnoreCase("s")) {
			System.out.println(dao.excluir(mat) ? "Professor excluído." : "Não encontrado.");
		} else {
			System.out.println("Exclusão cancelada.");
		}
	}

	// Lê os campos editáveis; em branco mantém o valor que já está no objeto (no insert, fica vazio/NULL)
	private static void preencher(Professor p) {
		p.setCpf(lerCpf(p.getCpf()));
		String depto = lerTexto("Departamento (código, ex.: DCOMP) [" + p.getDepartamento() + "]: ");
		if (!depto.isEmpty()) p.setDepartamento(depto.toUpperCase());
		p.setFormacao(escolher("Formação", TipoFormacao.values(), TipoFormacao::getRotulo, p.getFormacao()));
		p.setDataAdmissao(lerData("Data de admissão (AAAA-MM-DD) [" + p.getDataAdmissao() + "]: ", p.getDataAdmissao()));
		p.setJornada(escolher("Jornada", TipoJornada.values(), TipoJornada::getRotulo, p.getJornada()));
		p.setSalario(lerSalario(p.getSalario()));
	}

	private static String lerObrigatorio(String msg) {
		while (true) {
			String s = lerTexto(msg);
			if (!s.isEmpty()) return s;
			System.out.println("Campo obrigatório.");
		}
	}

	private static Long lerCpf(Long atual) {
		while (true) {
			String s = lerTexto("CPF do usuário vinculado (somente números) [" + atual + "]: ");
			if (s.isEmpty()) return atual;
			try {
				return Long.parseLong(s);
			} catch (NumberFormatException e) {
				System.out.println("Digite apenas números.");
			}
		}
	}

	private static Double lerSalario(Double atual) {
		while (true) {
			String s = lerTexto("Salário [" + atual + "]: ");
			if (s.isEmpty()) return atual;
			try {
				return Double.parseDouble(s.replace(',', '.'));
			} catch (NumberFormatException e) {
				System.out.println("Digite um número (ex.: 2500.50).");
			}
		}
	}

	// Mostra as opções do ENUM numeradas; Enter mantém o valor atual
	private static <E> E escolher(String titulo, E[] valores, Function<E, String> rotulo, E atual) {
		StringBuilder opcoes = new StringBuilder();
		for (int i = 0; i < valores.length; i++) {
			opcoes.append(i + 1).append(" = ").append(rotulo.apply(valores[i])).append("  ");
		}
		while (true) {
			String s = lerTexto(titulo + " (" + opcoes.toString().trim() + ") [" + atual + "]: ");
			if (s.isEmpty()) return atual;
			try {
				int n = Integer.parseInt(s);
				if (n >= 1 && n <= valores.length) return valores[n - 1];
			} catch (NumberFormatException e) {
				// cai na mensagem abaixo
			}
			System.out.println("Opção inválida.");
		}
	}
}
