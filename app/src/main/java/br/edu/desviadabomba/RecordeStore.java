// Autor: João Pedro Guimarães de Morais e Silva — matrícula 20251012000740
package br.edu.desviadabomba;

import android.content.Context;
import android.content.SharedPreferences;

/** Persistência local (SharedPreferences) do recorde e do apelido do jogador. */
public class RecordeStore {
    static final String ARQUIVO = "desvia_da_bomba";
    static final String CHAVE_RECORDE = "recorde";
    static final String CHAVE_APELIDO = "apelido";
    public static final String APELIDO_PADRAO = "Jogador";

    private final SharedPreferences prefs;

    public RecordeStore(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(ARQUIVO, Context.MODE_PRIVATE);
    }

    public int getRecorde() {
        return prefs.getInt(CHAVE_RECORDE, 0);
    }

    /** Grava a pontuação se superar o recorde. Retorna true quando houve novo recorde. */
    public boolean registrarPontuacao(int pontos) {
        if (pontos > getRecorde()) {
            prefs.edit().putInt(CHAVE_RECORDE, pontos).apply();
            return true;
        }
        return false;
    }

    public String getApelido() {
        return prefs.getString(CHAVE_APELIDO, APELIDO_PADRAO);
    }

    public void setApelido(String apelido) {
        String limpo = apelido == null ? "" : apelido.trim();
        prefs.edit().putString(CHAVE_APELIDO, limpo.isEmpty() ? APELIDO_PADRAO : limpo).apply();
    }

    public Dificuldade getDificuldade() {
        return Dificuldade.de(prefs.getString("dificuldade", null));
    }

    public void setDificuldade(Dificuldade d) {
        prefs.edit().putString("dificuldade", d.name()).apply();
    }

    public int getTempoLimite() {
        return prefs.getInt("tempo_limite", JogoRegras.DURACAO_PARTIDA_S);
    }

    public void setTempoLimite(int segundos) {
        prefs.edit().putInt("tempo_limite", segundos).apply();
    }
}
