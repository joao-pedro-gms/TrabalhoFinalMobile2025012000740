// Autor: João Pedro Guimarães de Morais e Silva — matrícula 20251012000740
package br.edu.desviadabomba;

import org.json.JSONException;
import org.json.JSONObject;

/** Uma linha já pronta para exibição, vinda de qualquer tipo de GET /ranking. */
public final class LinhaRanking {
    public final String titulo;
    public final String detalhe;
    public final String valor;
    public final String unidade;
    public final boolean recorde;

    LinhaRanking(String titulo, String detalhe, String valor, String unidade, boolean recorde) {
        this.titulo = titulo;
        this.detalhe = detalhe;
        this.valor = valor;
        this.unidade = unidade;
        this.recorde = recorde;
    }

    /** Interpreta um item do servidor: partida (tem "pontuacao") ou agregado por jogador. */
    static LinhaRanking de(JSONObject json, Ranking ranking) throws JSONException {
        String jogador = json.getString("jogador");
        if (json.has("pontuacao")) {
            Partida p = Partida.fromJson(json);
            String detalhe = Formato.dataBr(p.data) + "  •  " + Dificuldade.de(p.dificuldade).rotulo
                    + "  •  " + p.tempoLimite + " s";
            if (ranking == Ranking.DURACAO) {
                return new LinhaRanking(jogador, detalhe + "  •  " + p.pontuacao + " pts",
                        String.valueOf(p.duracao), "segundos", p.novoRecorde);
            }
            return new LinhaRanking(jogador, detalhe, String.valueOf(p.pontuacao), "pontos",
                    p.novoRecorde);
        }
        int partidas = json.getInt("partidas");
        String detalhe = partidas + (partidas == 1 ? " partida" : " partidas");
        switch (ranking) {
            case TOTAL:
                return new LinhaRanking(jogador, detalhe + "  •  melhor " + json.getInt("melhor"),
                        String.valueOf(json.getInt("total")), "pontos", false);
            case MEDIA:
                return new LinhaRanking(jogador, detalhe + "  •  melhor " + json.getInt("melhor"),
                        String.format(java.util.Locale.US, "%.1f", json.getDouble("media")),
                        "média", false);
            default:
                return new LinhaRanking(jogador, detalhe + "  •  total " + json.getInt("total"),
                        String.valueOf(json.getInt("melhor")), "pontos", false);
        }
    }
}
