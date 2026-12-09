// Autor: João Pedro Guimarães de Morais e Silva — matrícula 20251012000740
package br.edu.desviadabomba;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.json.JSONObject;
import org.junit.Test;

public class PartidaTest {

    @Test
    public void toJson_contemExatamenteOsCamposDoContrato() throws Exception {
        Partida p = new Partida("Joao", "2026-12-09T14:30:00", 120, 60, true);
        JSONObject json = p.toJson();
        assertEquals("Joao", json.getString("jogador"));
        assertEquals("2026-12-09T14:30:00", json.getString("data"));
        assertEquals(120, json.getInt("pontuacao"));
        assertEquals(60, json.getInt("duracao"));
        assertTrue(json.getBoolean("novoRecorde"));
        assertEquals("NORMAL", json.getString("dificuldade"));
        assertEquals(60, json.getInt("tempoLimite"));
        assertEquals(7, json.length());
    }

    @Test
    public void fromJson_aceitaRespostaDoServidorComId() throws Exception {
        JSONObject json = new JSONObject(
                "{\"id\":7,\"jogador\":\"Maria\",\"data\":\"2026-12-10T08:00:00\","
                        + "\"pontuacao\":90,\"duracao\":42,\"novoRecorde\":false}");
        Partida p = Partida.fromJson(json);
        assertEquals("Maria", p.jogador);
        assertEquals("2026-12-10T08:00:00", p.data);
        assertEquals(90, p.pontuacao);
        assertEquals(42, p.duracao);
        assertEquals(false, p.novoRecorde);
    }

    @Test
    public void roundTrip_preservaOsDados() throws Exception {
        Partida original = new Partida("Zé", "2026-01-01T00:00:00", 0, 3, false);
        Partida volta = Partida.fromJson(original.toJson());
        assertEquals(original.jogador, volta.jogador);
        assertEquals(original.pontuacao, volta.pontuacao);
        assertEquals(original.duracao, volta.duracao);
    }

    @Test
    public void fromJson_preservaDificuldadeETempo() throws Exception {
        Partida p = Partida.fromJson(new Partida("A", "2026-01-01T00:00:00", 10, 5, false,
                "DIFICIL", 90).toJson());
        assertEquals("DIFICIL", p.dificuldade);
        assertEquals(90, p.tempoLimite);
    }
}
