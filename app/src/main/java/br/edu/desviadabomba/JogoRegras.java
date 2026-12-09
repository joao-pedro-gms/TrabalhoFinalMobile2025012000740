// Autor: João Pedro Guimarães de Morais e Silva — matrícula 20251012000740
package br.edu.desviadabomba;

import java.util.Random;

/** Regras e curva de dificuldade do jogo (sem dependência de Android, testável). */
public final class JogoRegras {
    public static final int DURACAO_PARTIDA_S = 60;
    /** Durações selecionáveis na tela inicial (segundos). */
    public static final int[] DURACOES_S = {30, 60, 90, 120};
    public static final int VIDAS_INICIAIS = 3;

    private static final double CHANCE_DOURADA = 0.05;

    private JogoRegras() {}

    public static int valor(TipoItem tipo) {
        switch (tipo) {
            case FRUTA:
                return 10;
            case DOURADA:
                return 30;
            default:
                return 0;
        }
    }

    /** Tempo que um item leva para atravessar a tela: 4500 ms caindo até 1400 ms (escalado pela dificuldade). */
    public static int duracaoQuedaMs(int pontos, Dificuldade d) {
        return (int) Math.round(Math.max(1400, 4500 - pontos * 10) * d.fatorQueda);
    }

    public static int duracaoQuedaMs(int pontos) {
        return duracaoQuedaMs(pontos, Dificuldade.NORMAL);
    }

    /** Intervalo entre itens: 900 ms caindo até 380 ms (escalado pela dificuldade). */
    public static int intervaloSpawnMs(int pontos, Dificuldade d) {
        return (int) Math.round(Math.max(380, 900 - pontos * 2) * d.fatorIntervalo);
    }

    public static int intervaloSpawnMs(int pontos) {
        return intervaloSpawnMs(pontos, Dificuldade.NORMAL);
    }

    /** Probabilidade de bomba: parte da base da dificuldade e sobe até 25 pontos percentuais acima. */
    public static double chanceBomba(int pontos, Dificuldade d) {
        return Math.min(d.bombaInicial + 0.25, d.bombaInicial + pontos * 0.0008);
    }

    public static double chanceBomba(int pontos) {
        return chanceBomba(pontos, Dificuldade.NORMAL);
    }

    public static TipoItem sortear(int pontos, Random random, Dificuldade d) {
        if (random.nextDouble() < chanceBomba(pontos, d)) return TipoItem.BOMBA;
        return random.nextDouble() < CHANCE_DOURADA ? TipoItem.DOURADA : TipoItem.FRUTA;
    }

    public static TipoItem sortear(int pontos, Random random) {
        return sortear(pontos, random, Dificuldade.NORMAL);
    }
}
