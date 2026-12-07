package br.ufs.engdados;

import static br.ufs.engdados.util.Entrada.lerData;
import static br.ufs.engdados.util.Entrada.lerInt;
import static br.ufs.engdados.util.Entrada.lerTexto;

import com.mongodb.ErrorCategory;
import com.mongodb.MongoException;
import com.mongodb.MongoWriteException;

import br.ufs.engdados.config.MongoConexao;
import br.ufs.engdados.modelo.Curso;
import br.ufs.engdados.modelo.Vinculo;
import br.ufs.engdados.mongo.CursoMongoDAO;
import br.ufs.engdados.mongo.VinculoMongoDAO;

// Menu do CRUD NoSQL (Parte 2) de curso e vínculo
public class MainMongoCursoVinculo {

	private static final int CODIGO_VALIDACAO = 121;

	private static CursoMongoDAO cursos;
	private static VinculoMongoDAO vinculos;

	public static void main(String[] args) {
		try {
			cursos = new CursoMongoDAO();
			vinculos = new VinculoMongoDAO();
		} catch (MongoException e) {
			System.out.println("Não foi possível conectar ao MongoDB: " + e.getMessage());
			MongoConexao.fechar();
			return;
		}
		int op;
		do {
			System.out.println("\n=== CRUD MongoDB ===");
			System.out.println("1 - Curso  2 - Vínculo  0 - Sair");
			op = lerInt("Opção: ");
			switch (op) {
			case 1 -> menuCurso();
			case 2 -> menuVinculo();
			case 0 -> System.out.println("Até mais!");
			default -> System.out.println("Opção inválida.");
			}
		} while (op != 0);
		MongoConexao.fechar();
	}

	// ---------------------------------------------------------------- Curso

	private static void menuCurso() {
		int op;
		do {
			System.out.println("\n--- Curso ---");
			System.out.println("1 - Inserir  2 - Listar  3 - Buscar por id  4 - Atualizar  5 - Excluir  0 - Voltar");
			op = lerInt("Opção: ");
			try {
				switch (op) {
				case 1 -> {
					Curso c = new Curso();
					preencherCurso(c);
					System.out.println("Curso inserido com id " + cursos.inserir(c).getId() + ".");
				}
				case 2 -> cursos.listar().forEach(System.out::println);
				case 3 -> {
					Curso c = cursos.buscarPorId(lerInt("Id do curso: "));
					System.out.println(c == null ? "Não encontrado." : c);
				}
				case 4 -> {
					Curso c = cursos.buscarPorId(lerInt("Id do curso a atualizar: "));
					if (c == null) {
						System.out.println("Não encontrado.");
					} else {
						System.out.println("Atual: " + c + "\n(Enter mantém o valor atual)");
						preencherCurso(c);
						System.out.println(cursos.atualizar(c) ? "Curso atualizado." : "Nada foi alterado.");
					}
				}
				case 5 -> excluirCurso();
				case 0 -> { }
				default -> System.out.println("Opção inválida.");
				}
			} catch (MongoWriteException e) {
				System.out.println(mensagemCurso(e));
			} catch (MongoException e) {
				System.out.println("Erro no MongoDB: " + e.getMessage());
			}
		} while (op != 0);
	}

	private static void excluirCurso() {
		int id = lerInt("Id do curso a excluir: ");
		if (cursos.buscarPorId(id) == null) {
			System.out.println("Não encontrado.");
			return;
		}
		System.out.println("Efeito da exclusão: " + cursos.contarVinculos(id)
				+ " vínculo(s) ficarão com curso = null (equivale ao ON DELETE SET NULL).");
		if (lerTexto("Confirma a exclusão? (s/N): ").equalsIgnoreCase("s")) {
			System.out.println(cursos.excluir(id) ? "Curso excluído." : "Não encontrado.");
		} else {
			System.out.println("Exclusão cancelada.");
		}
	}

	// Em branco mantém o valor atual; no insert (valores null) o campo vai vazio e o validador decide
	// se aceita (grau, campus, nivel podem ser null; nome e turno são obrigatórios).
	private static void preencherCurso(Curso c) {
		String nome = lerTexto("Nome [" + c.getNome() + "]: ");
		if (!nome.isEmpty()) c.setNome(nome);
		String grau = lerTexto("Grau (" + Curso.GRAUS + ") [" + c.getGrau() + "]: ");
		if (!grau.isEmpty()) c.setGrau(grau);
		String turno = lerTexto("Turno (" + Curso.TURNOS + ") [" + c.getTurno() + "]: ");
		if (!turno.isEmpty()) c.setTurno(turno);
		String campus = lerTexto("Campus [" + c.getCampus() + "]: ");
		if (!campus.isEmpty()) c.setCampus(campus);
		String nivel = lerTexto("Nível (" + Curso.NIVEIS + ") [" + c.getNivel() + "]: ");
		if (!nivel.isEmpty()) c.setNivel(nivel);
	}

	private static String mensagemCurso(MongoWriteException e) {
		if (e.getError().getCategory() == ErrorCategory.DUPLICATE_KEY) {
			return "Já existe um curso com esse nome, turno, campus e nível.";
		}
		if (e.getCode() == CODIGO_VALIDACAO) {
			return "Dados inválidos: nome e turno são obrigatórios; grau, turno e nível aceitam só os valores listados.";
		}
		return "Erro ao gravar no MongoDB: " + e.getError().getMessage();
	}

	// -------------------------------------------------------------- Vínculo

	private static void menuVinculo() {
		int op;
		do {
			System.out.println("\n--- Vínculo ---");
			System.out.println("1 - Inserir  2 - Listar  3 - Buscar por id  4 - Listar por estudante  5 - Atualizar  6 - Excluir  0 - Voltar");
			op = lerInt("Opção: ");
			try {
				switch (op) {
				case 1 -> {
					Vinculo v = new Vinculo();
					preencherVinculo(v);
					System.out.println("Vínculo inserido com id " + vinculos.inserir(v).getId() + ".");
				}
				case 2 -> vinculos.listar().forEach(System.out::println);
				case 3 -> {
					Vinculo v = vinculos.buscarPorId(lerInt("Id do vínculo: "));
					System.out.println(v == null ? "Não encontrado." : v);
				}
				case 4 -> vinculos.listarPorEstudante(lerTexto("Matrícula do estudante: ")).forEach(System.out::println);
				case 5 -> {
					Vinculo v = vinculos.buscarPorId(lerInt("Id do vínculo a atualizar: "));
					if (v == null) {
						System.out.println("Não encontrado.");
					} else {
						System.out.println("Atual: " + v + "\n(Enter mantém o valor atual)");
						preencherVinculo(v);
						System.out.println(vinculos.atualizar(v) ? "Vínculo atualizado." : "Nada foi alterado.");
					}
				}
				case 6 -> System.out.println(vinculos.excluir(lerInt("Id do vínculo a excluir: ")) ? "Vínculo excluído." : "Não encontrado.");
				case 0 -> { }
				default -> System.out.println("Opção inválida.");
				}
			} catch (IllegalArgumentException e) {
				System.out.println(e.getMessage()); // referência a estudante/curso inexistente
			} catch (MongoWriteException e) {
				System.out.println(mensagemVinculo(e));
			} catch (MongoException e) {
				System.out.println("Erro no MongoDB: " + e.getMessage());
			}
		} while (op != 0);
	}

	private static void preencherVinculo(Vinculo v) {
		String mat = lerTexto("Matrícula do estudante [" + v.getMatEstudante() + "]: ");
		if (!mat.isEmpty()) v.setMatEstudante(mat);
		v.setCurso(lerCurso(v.getCurso()));
		v.setDataEntrada(lerData("Data de entrada (AAAA-MM-DD) [" + v.getDataEntrada() + "]: ", v.getDataEntrada()));
		String status = lerTexto("Status (" + Vinculo.STATUS + ") [" + v.getStatus() + "]: ");
		if (!status.isEmpty()) v.setStatus(status);
		v.setDataSaida(lerData("Data de saída (AAAA-MM-DD) [" + v.getDataSaida() + "]: ", v.getDataSaida()));
	}

	private static Integer lerCurso(Integer atual) {
		while (true) {
			String s = lerTexto("Id do curso [" + atual + "]: ");
			if (s.isEmpty()) return atual;
			try {
				return Integer.parseInt(s);
			} catch (NumberFormatException e) {
				System.out.println("Digite um número.");
			}
		}
	}

	private static String mensagemVinculo(MongoWriteException e) {
		if (e.getCode() == CODIGO_VALIDACAO) {
			return "Dados inválidos: matrícula até 7 caracteres; status só aceita os valores listados.";
		}
		return "Erro ao gravar no MongoDB: " + e.getError().getMessage();
	}
}
