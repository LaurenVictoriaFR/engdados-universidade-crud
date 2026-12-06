package br.ufs.engdados;

import static br.ufs.engdados.util.Entrada.lerInt;
import static br.ufs.engdados.util.Entrada.lerTexto;

import java.sql.SQLException;
import java.util.List;

import br.ufs.engdados.modelo.Leciona;
import br.ufs.engdados.modelo.Turma;
import br.ufs.engdados.relacional.LecionaDAO;
import br.ufs.engdados.relacional.TurmaDAO;

// Menu do CRUD relacional de turma e leciona
// Cada operação mostra o efeito no banco (antes e depois) para o vídeo
public class MainTurmaLeciona {

	private static final TurmaDAO turmaDAO = new TurmaDAO();
	private static final LecionaDAO lecionaDAO = new LecionaDAO();

	public static void main(String[] args) {
		int op;
		do {
			System.out.println("\n---------- CRUD Relacional - Turma ----------");
			System.out.println("1 - Inserir turma");
			System.out.println("2 - Listar turmas");
			System.out.println("3 - Buscar turma por id");
			System.out.println("4 - Atualizar turma");
			System.out.println("5 - Excluir turma");
			System.out.println("---------- CRUD Relacional - Leciona ----------");
			System.out.println("6 - Inserir professor em uma turma");
			System.out.println("7 - Listar todos");
			System.out.println("8 - Listar por turma");
			System.out.println("9 - Listar por professor");
			System.out.println("10 - Trocar professor da turma");
			System.out.println("11 - Excluir professor da turma");
			System.out.println("0 - Sair");
			op = lerInt("Opção: ");
			try {
				switch (op) {
				case 1 -> inserirTurma();
				case 2 -> mostrarTurmas(turmaDAO.listar());
				case 3 -> buscarTurma();
				case 4 -> atualizarTurma();
				case 5 -> excluirTurma();
				case 6 -> inserirLeciona();
				case 7 -> mostrarLeciona(lecionaDAO.listar());
				case 8 -> mostrarLeciona(lecionaDAO.listarPorTurma(lerInt("id da turma: ")));
				case 9 -> mostrarLeciona(lecionaDAO.listarPorProfessor(lerTexto("Matrícula do professor: ")));
				case 10 -> trocarProfessor();
				case 11 -> excluirLeciona();
				case 0 -> System.out.println("Até mais!");
				default -> System.out.println("Opção inválida.");
				}
			} catch (SQLException e) {
				System.out.println(mensagemDeErro(e));
			}
		} while (op != 0);
	}

	private static String mensagemDeErro(SQLException e) {
		String estado = e.getSQLState() == null ? "" : e.getSQLState();
		String msg = e.getMessage() == null ? "" : e.getMessage();
		return switch (estado) {
		case "23505" -> msg.contains("uq_turma")
				? "Já existe uma turma dessa disciplina com o mesmo número, semestre e ano."
				: msg.contains("pk_leciona")
						? "Esse professor já leciona essa turma."
						: "Já existe um registro com essa chave.";
		case "23503" -> msg.contains("fk_disciplina") ? "Dados inválidos: a disciplina informada não existe."
				: msg.contains("fk_semestre") ? "Dados inválidos: esse ano e semestre não existem."
				: msg.contains("fk_turma") ? "Dados inválidos: a turma informada não existe."
				: msg.contains("fk_professor") ? "Dados inválidos: o professor informado não existe (confira a matrícula)."
				: "Dados inválidos: um dos valores informados não existe.";
		case "23502" -> "Dados inválidos: há um campo obrigatório vazio.";
		case "22003" -> "Dados inválidos: número fora do limite permitido.";
		case "22001" -> "Dados inválidos: texto maior que o permitido.";
		case "22P02" -> "Dados inválidos: valor em formato incorreto.";
		default -> estado.startsWith("08")
				? "Não foi possível conectar ao banco: " + msg
				: "Erro no banco: " + msg;
		};
	}

	// ---------- turma ----------

	private static void inserirTurma() throws SQLException {
		Turma t = new Turma();
		t.setCodDisc(lerTexto("Código da disciplina: "));
		t.setNumero(lerInt("Número da turma: "));
		t.setAno(lerInt("Ano: "));
		t.setSemestre(lerInt("Semestre: "));
		int id = turmaDAO.inserir(t);
		System.out.println("Turma inserida. Linha no banco: " + turmaDAO.buscarPorId(id));
	}

	private static void mostrarTurmas(List<Turma> lista) {
		if (lista.isEmpty()) {
			System.out.println("Nenhuma turma cadastrada.");
		}
		lista.forEach(System.out::println);
	}

	private static void buscarTurma() throws SQLException {
		Turma t = turmaDAO.buscarPorId(lerInt("id da turma: "));
		System.out.println(t == null ? "Não encontrada." : t);
	}

	private static void atualizarTurma() throws SQLException {
		Turma t = turmaDAO.buscarPorId(lerInt("id da turma a atualizar: "));
		if (t == null) {
			System.out.println("Não encontrada.");
			return;
		}
		String antes = t.toString();
		System.out.println("Atual: " + antes + "\n(Enter mantém o valor atual)");
		String disc = lerTexto("Disciplina [" + t.getCodDisc() + "]: ");
		if (!disc.isEmpty()) t.setCodDisc(disc);
		t.setNumero(lerIntOuManter("Número", t.getNumero()));
		t.setAno(lerIntOuManter("Ano", t.getAno()));
		t.setSemestre(lerIntOuManter("Semestre", t.getSemestre()));
		turmaDAO.atualizar(t);
		System.out.println("Antes : " + antes);
		System.out.println("Depois: " + turmaDAO.buscarPorId(t.getIdTurma()));
	}

	private static Integer lerIntOuManter(String nome, Integer atual) {
		while (true) {
			String s = lerTexto(nome + " [" + atual + "]: ");
			if (s.isEmpty()) return atual;
			try {
				return Integer.parseInt(s);
			} catch (NumberFormatException e) {
				System.out.println("Digite um número.");
			}
		}
	}

	private static void excluirTurma() throws SQLException {
		int id = lerInt("id da turma a excluir: ");
		Turma antes = turmaDAO.buscarPorId(id);
		if (antes == null) {
			System.out.println("Não encontrada.");
			return;
		}
		int lecionaAntes = lecionaDAO.contarPorTurma(id);
		try {
			turmaDAO.excluir(id);
		} catch (SQLException e) {
			// 23503 ao excluir: outra tabela (ex.: cursa) ainda aponta para a turma
			if ("23503".equals(e.getSQLState())) {
				System.out.println("Não é possível excluir: existem registros que dependem dessa turma.");
				return;
			}
			throw e;
		}
		System.out.println("Turma excluída: " + antes);
		System.out.println("Linhas de leciona dessa turma: antes " + lecionaAntes
				+ ", depois " + lecionaDAO.contarPorTurma(id) + " (ON DELETE CASCADE)");
	}

	// ---------- leciona ----------

	private static void mostrarLeciona(List<Leciona> lista) {
		if (lista.isEmpty()) {
			System.out.println("Nenhuma linha.");
		}
		lista.forEach(System.out::println);
	}

	private static void inserirLeciona() throws SQLException {
		int idTurma = lerInt("id da turma: ");
		lecionaDAO.inserir(new Leciona(idTurma, lerTexto("Matrícula do professor: ")));
		System.out.println("Inserido. Professores da turma agora:");
		mostrarLeciona(lecionaDAO.listarPorTurma(idTurma));
	}

	private static void trocarProfessor() throws SQLException {
		int idTurma = lerInt("id da turma: ");
		String atual = lerTexto("Matrícula do professor atual: ");
		String nova = lerTexto("Matrícula do novo professor: ");
		System.out.println("Antes:");
		mostrarLeciona(lecionaDAO.listarPorTurma(idTurma));
		if (!lecionaDAO.trocarProfessor(idTurma, atual, nova)) {
			System.out.println("Essa turma não tem esse professor.");
			return;
		}
		System.out.println("Depois:");
		mostrarLeciona(lecionaDAO.listarPorTurma(idTurma));
	}

	private static void excluirLeciona() throws SQLException {
		int idTurma = lerInt("id da turma: ");
		String mat = lerTexto("Matrícula do professor: ");
		if (!lecionaDAO.excluir(idTurma, mat)) {
			System.out.println("Essa turma não tem esse professor.");
			return;
		}
		System.out.println("Excluído. Professores da turma agora:");
		mostrarLeciona(lecionaDAO.listarPorTurma(idTurma));
	}
}