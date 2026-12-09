// Autor: João Pedro Guimarães de Morais e Silva — matrícula 20251012000740
package br.edu.desviadabomba;

/** Tipos de ranking oferecidos por GET /ranking?tipo=... */
public enum Ranking {
    MELHORES("melhores", "Melhores partidas", true),
    JOGADORES("jogadores", "Melhor por jogador", true),
    TOTAL("total", "Pontos acumulados", true),
    MEDIA("media", "Média", true),
    DURACAO("duracao", "Mais longas", true),
    RECENTES("recentes", "Recentes", false);

    public final String tipo;
    public final String rotulo;
    /** Se as três primeiras linhas recebem medalha. */
    public final boolean medalhas;

    Ranking(String tipo, String rotulo, boolean medalhas) {
        this.tipo = tipo;
        this.rotulo = rotulo;
        this.medalhas = medalhas;
    }
}
