// Autor: João Pedro Guimarães de Morais e Silva — matrícula 20251012000740
package br.edu.desviadabomba;

/** Nível de dificuldade escolhido na tela inicial: ajusta velocidade, frequência e bombas. */
public enum Dificuldade {
    FACIL("Fácil", 1.3, 1.25, 0.10),
    NORMAL("Normal", 1.0, 1.0, 0.20),
    DIFICIL("Difícil", 0.75, 0.75, 0.30);

    public final String rotulo;
    /** Multiplica o tempo de queda (maior = mais lento). */
    public final double fatorQueda;
    /** Multiplica o intervalo entre itens (maior = menos itens). */
    public final double fatorIntervalo;
    /** Chance inicial de bomba. */
    public final double bombaInicial;

    Dificuldade(String rotulo, double fatorQueda, double fatorIntervalo, double bombaInicial) {
        this.rotulo = rotulo;
        this.fatorQueda = fatorQueda;
        this.fatorIntervalo = fatorIntervalo;
        this.bombaInicial = bombaInicial;
    }

    /** Converte o texto do servidor/preferências; valor desconhecido vira NORMAL. */
    public static Dificuldade de(String nome) {
        if (nome != null) {
            for (Dificuldade d : values()) {
                if (d.name().equalsIgnoreCase(nome.trim())) return d;
            }
        }
        return NORMAL;
    }
}
