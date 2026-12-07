package br.ufs.engdados.modelo;

// Espelha o ENUM universidade.tipo_formacao ('Graduação', 'Especialização', 'Mestrado', 'Doutorado').
// Os rótulos têm acento, então o nome da constante Java é diferente do valor gravado no banco.
public enum TipoFormacao {

	GRADUACAO("Graduação"), ESPECIALIZACAO("Especialização"), MESTRADO("Mestrado"), DOUTORADO("Doutorado");

	private final String rotulo;

	TipoFormacao(String rotulo) {
		this.rotulo = rotulo;
	}

	public String getRotulo() {
		return rotulo;
	}

	// Converte o texto que veio do banco para a constante Java (null se o banco devolveu NULL)
	public static TipoFormacao deRotulo(String rotulo) {
		if (rotulo == null) {
			return null;
		}
		for (TipoFormacao t : values()) {
			if (t.rotulo.equals(rotulo)) {
				return t;
			}
		}
		throw new IllegalArgumentException("Formação desconhecida: " + rotulo);
	}

	@Override
	public String toString() {
		return rotulo;
	}
}
