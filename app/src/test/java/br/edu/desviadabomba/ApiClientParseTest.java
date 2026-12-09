// Autor: João Pedro Guimarães de Morais e Silva — matrícula 20251012000740
package br.edu.desviadabomba;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.List;
import org.json.JSONException;
import org.junit.Test;

public class ApiClientParseTest {

    @Test
    public void parseRanking_vazio() throws Exception {
        assertTrue(ApiClient.parseRanking("[]", Ranking.MELHORES).isEmpty());
    }

    @Test
    public void parseRanking_partidas() throws Exception {
        String json = "[{\"id\":1,\"jogador\":\"A\",\"data\":\"2026-12-01T10:00:00\","
                + "\"pontuacao\":10,\"duracao\":45,\"novoRecorde\":true,"
                + "\"dificuldade\":\"DIFICIL\",\"tempoLimite\":90}]";
        List<LinhaRanking> l = ApiClient.parseRanking(json, Ranking.MELHORES);
        assertEquals("A", l.get(0).titulo);
        assertEquals("10", l.get(0).valor);
        assertTrue(l.get(0).recorde);
        assertTrue(l.get(0).detalhe.contains("Difícil"));
        assertEquals("45", ApiClient.parseRanking(json, Ranking.DURACAO).get(0).valor);
    }

    @Test
    public void parseRanking_agregados() throws Exception {
        String json = "[{\"jogador\":\"Ana\",\"partidas\":2,\"melhor\":200,\"total\":300,\"media\":150.0}]";
        assertEquals("200", ApiClient.parseRanking(json, Ranking.JOGADORES).get(0).valor);
        assertEquals("300", ApiClient.parseRanking(json, Ranking.TOTAL).get(0).valor);
        assertEquals("150.0", ApiClient.parseRanking(json, Ranking.MEDIA).get(0).valor);
    }

    @Test(expected = JSONException.class)
    public void parseRanking_jsonMalformadoLancaExcecao() throws Exception {
        ApiClient.parseRanking("<html>erro</html>", Ranking.MELHORES);
    }

    @Test(expected = JSONException.class)
    public void parseRanking_itemSemCamposLancaExcecao() throws Exception {
        ApiClient.parseRanking("[{\"jogador\":\"A\"}]", Ranking.TOTAL);
    }
}
