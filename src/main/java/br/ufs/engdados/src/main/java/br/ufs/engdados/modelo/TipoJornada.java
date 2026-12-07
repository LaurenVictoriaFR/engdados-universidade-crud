package br.ufs.engdados.modelo;

// Espelha o ENUM universidade.tipo_jornada ('20h', '40h', 'DE').
// O nome da constante Java não pode começar com número, por isso guardamos o rótulo do banco à parte.
public enum TipoJornada {

	J20H("20h"), J40H("40h"), DE("DE");

	private final String rotulo;

	TipoJornada(String rotulo) {
		this.rotulo = rotulo;
	}

	public String getRotulo() {
		return rotulo;
	}

	// Converte o texto que veio do banco para a constante Java (null se o banco devolveu NULL)
	public static TipoJornada deRotulo(String rotulo) {
		if (rotulo == null) {
			return null;
		}
		for (TipoJornada t : values()) {
			if (t.rotulo.equals(rotulo)) {
				return t;
			}
		}
		throw new IllegalArgumentException("Jornada desconhecida: " + rotulo);
	}

	@Override
	public String toString() {
		return rotulo;
	}
}
