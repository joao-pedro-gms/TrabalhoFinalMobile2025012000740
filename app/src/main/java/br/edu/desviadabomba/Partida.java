// Autor: João Pedro Guimarães de Morais e Silva — matrícula 20251012000740
package br.edu.desviadabomba;

import org.json.JSONException;
import org.json.JSONObject;

/** Uma partida registrada no WebService (contrato JSON em README). */
public class Partida {
    public final String jogador;
    /** Formato ISO sem fuso: yyyy-MM-dd'T'HH:mm:ss */
    public final String data;
    public final int pontuacao;
    /** Duração da partida em segundos. */
    public final int duracao;
    public final boolean novoRecorde;
    /** Dificuldade escolhida (nome do enum {@link Dificuldade}). */
    public final String dificuldade;
    /** Tempo limite configurado para a partida, em segundos. */
    public final int tempoLimite;

    public Partida(String jogador, String data, int pontuacao, int duracao, boolean novoRecorde) {
        this(jogador, data, pontuacao, duracao, novoRecorde, Dificuldade.NORMAL.name(),
                JogoRegras.DURACAO_PARTIDA_S);
    }

    public Partida(String jogador, String data, int pontuacao, int duracao, boolean novoRecorde,
                   String dificuldade, int tempoLimite) {
        this.dificuldade = dificuldade;
        this.tempoLimite = tempoLimite;
        this.jogador = jogador;
        this.data = data;
        this.pontuacao = pontuacao;
        this.duracao = duracao;
        this.novoRecorde = novoRecorde;
    }

    /** JSON enviado no POST (sem id: quem atribui o id é o servidor). */
    public JSONObject toJson() {
        try {
            JSONObject json = new JSONObject();
            json.put("jogador", jogador);
            json.put("data", data);
            json.put("pontuacao", pontuacao);
            json.put("duracao", duracao);
            json.put("novoRecorde", novoRecorde);
            json.put("dificuldade", dificuldade);
            json.put("tempoLimite", tempoLimite);
            return json;
        } catch (JSONException e) {
            throw new IllegalStateException(e);
        }
    }

    public static Partida fromJson(JSONObject json) throws JSONException {
        return new Partida(
                json.getString("jogador"),
                json.getString("data"),
                json.getInt("pontuacao"),
                json.getInt("duracao"),
                json.getBoolean("novoRecorde"),
                Dificuldade.de(json.optString("dificuldade", null)).name(),
                json.optInt("tempoLimite", JogoRegras.DURACAO_PARTIDA_S));
    }
}
