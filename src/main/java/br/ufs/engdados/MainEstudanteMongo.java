package br.ufs.engdados;

import static br.ufs.engdados.util.Entrada.lerInt;
import static br.ufs.engdados.util.Entrada.lerTexto;

import com.mongodb.ErrorCategory;
import com.mongodb.MongoException;
import com.mongodb.MongoWriteException;

import br.ufs.engdados.config.MongoConexao;
import br.ufs.engdados.modelo.Estudante;
import br.ufs.engdados.mongo.EstudanteMongoDAO;

// Menu do CRUD MongoDB de estudante
// Cada operacao mostra o efeito no banco (antes e depois) para o video
public class MainEstudanteMongo {

	private static final int CODIGO_VALIDACAO = 121;

	public static void main(String[] args) {
		EstudanteMongoDAO dao;
		try {
			dao = new EstudanteMongoDAO();
		} catch (MongoException e) {
			System.out.println("Não foi possível conectar ao MongoDB: " + e.getMessage());
			MongoConexao.fechar();
			return;
		}
		int op;
		do {
			System.out.println("\n---------- CRUD MongoDB - Estudante ----------");
			System.out.println("1 - Inserir estudante");
			System.out.println("2 - Listar estudantes");
			System.out.println("3 - Buscar estudante por matrícula");
			System.out.println("4 - Atualizar estudante");
			System.out.println("5 - Excluir estudante");
			System.out.println("0 - Sair");
			op = lerInt("Opção: ");
			try {
				switch (op) {
				case 1 -> {
					Estudante e = new Estudante();
					e.setMatEstudante(lerTexto("Matrícula: "));
					e.setCpf(lerLong("CPF do usuário (Enter = sem CPF)", null));
					e.setMc(lerDouble("MC (Enter = vazio)", null));
					e.setAnoIngresso(lerInteiro("Ano de ingresso (Enter = vazio)", null));
					dao.inserir(e);
					System.out.println("Estudante inserido. Documento no banco: " + dao.buscarPorMatricula(e.getMatEstudante()));
				}
				case 2 -> {
					var lista = dao.listar();
					System.out.println(lista.isEmpty() ? "Nenhum estudante cadastrado." : lista.size() + " estudante(s):");
					lista.forEach(System.out::println);
				}
				case 3 -> {
					Estudante e = dao.buscarPorMatricula(lerTexto("Matrícula: "));
					System.out.println(e == null ? "Não encontrado." : e);
				}
				case 4 -> atualizar(dao);
				case 5 -> excluir(dao);
				case 0 -> System.out.println("Até mais!");
				default -> System.out.println("Opção inválida.");
				}
			} catch (MongoWriteException e) {
				System.out.println(mensagemDeEscrita(e));
			} catch (IllegalArgumentException | IllegalStateException e) {
				System.out.println(e.getMessage());
			} catch (MongoException e) {
				System.out.println("Erro no MongoDB: " + e.getMessage());
			}
		} while (op != 0);
		MongoConexao.fechar();
	}

	private static void atualizar(EstudanteMongoDAO dao) {
		Estudante e = dao.buscarPorMatricula(lerTexto("Matrícula do estudante a atualizar: "));
		if (e == null) {
			System.out.println("Não encontrado.");
			return;
		}
		String antes = e.toString();
		System.out.println("Atual: " + antes + "\n(Enter mantém o valor atual, \"nulo\" deixa vazio)");
		e.setCpf(lerLong("CPF", e.getCpf()));
		e.setMc(lerDouble("MC", e.getMc()));
		e.setAnoIngresso(lerInteiro("Ano de ingresso", e.getAnoIngresso()));
		dao.atualizar(e);
		System.out.println("Antes : " + antes);
		System.out.println("Depois: " + dao.buscarPorMatricula(e.getMatEstudante()));
	}

	private static void excluir(EstudanteMongoDAO dao) {
		String mat = lerTexto("Matrícula do estudante a excluir: ");
		Estudante antes = dao.buscarPorMatricula(mat);
		if (antes == null) {
			System.out.println("Não encontrado.");
			return;
		}
		int cursaAntes = dao.contarCursa(mat);
		dao.excluir(mat);
		System.out.println("Estudante excluído: " + antes);
		System.out.println("Documentos de cursa desse estudante: antes " + cursaAntes
				+ ", depois " + dao.contarCursa(mat) + " (CASCADE feito no código)");
	}

	private static String mensagemDeEscrita(MongoWriteException e) {
		String detalhe = e.getError().getMessage();
		if (e.getError().getCategory() == ErrorCategory.DUPLICATE_KEY) {
			return detalhe.contains("cpf")
					? "Já existe um estudante com esse CPF."
					: "Já existe um estudante com essa matrícula.";
		}
		if (e.getCode() == CODIGO_VALIDACAO) {
			return "Dados inválidos: confira a matrícula (até 7 caracteres) e o CPF (até 13 dígitos).";
		}
		return "Erro ao gravar no MongoDB: " + detalhe;
	}

	// Leitura de campos opcionais: Enter mantém o valor atual e "nulo" deixa vazio
	private static Long lerLong(String nome, Long atual) {
		while (true) {
			String s = lerTexto(nome + " [" + atual + "]: ");
			if (s.isEmpty()) return atual;
			if (s.equalsIgnoreCase("nulo")) return null;
			try {
				return Long.parseLong(s);
			} catch (NumberFormatException ex) {
				System.out.println("Digite um número inteiro.");
			}
		}
	}

	private static Integer lerInteiro(String nome, Integer atual) {
		while (true) {
			String s = lerTexto(nome + " [" + atual + "]: ");
			if (s.isEmpty()) return atual;
			if (s.equalsIgnoreCase("nulo")) return null;
			try {
				return Integer.parseInt(s);
			} catch (NumberFormatException ex) {
				System.out.println("Digite um número inteiro.");
			}
		}
	}

	private static Double lerDouble(String nome, Double atual) {
		while (true) {
			String s = lerTexto(nome + " [" + atual + "]: ");
			if (s.isEmpty()) return atual;
			if (s.equalsIgnoreCase("nulo")) return null;
			try {
				return Double.parseDouble(s.replace(',', '.'));
			} catch (NumberFormatException ex) {
				System.out.println("Digite um número (ex.: 7.5).");
			}
		}
	}
}
