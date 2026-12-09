// Autor: João Pedro Guimarães de Morais e Silva — matrícula 20251012000740
package br.edu.desviadabomba;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Random;
import org.junit.Test;

public class JogoRegrasTest {

    @Test
    public void valores_frutaDouradaEBomba() {
        assertEquals(10, JogoRegras.valor(TipoItem.FRUTA));
        assertEquals(30, JogoRegras.valor(TipoItem.DOURADA));
        assertEquals(0, JogoRegras.valor(TipoItem.BOMBA));
    }

    @Test
    public void duracaoQueda_decrescenteComLimites() {
        assertEquals(4500, JogoRegras.duracaoQuedaMs(0));
        assertTrue(JogoRegras.duracaoQuedaMs(100) < JogoRegras.duracaoQuedaMs(0));
        assertEquals(1400, JogoRegras.duracaoQuedaMs(100000));
    }

    @Test
    public void intervaloSpawn_decrescenteComLimites() {
        assertEquals(900, JogoRegras.intervaloSpawnMs(0));
        assertTrue(JogoRegras.intervaloSpawnMs(100) < JogoRegras.intervaloSpawnMs(0));
        assertEquals(380, JogoRegras.intervaloSpawnMs(100000));
    }

    @Test
    public void chanceBomba_cresceAteOTeto() {
        assertEquals(0.20, JogoRegras.chanceBomba(0), 1e-9);
        assertTrue(JogoRegras.chanceBomba(200) > JogoRegras.chanceBomba(0));
        assertEquals(0.45, JogoRegras.chanceBomba(100000), 1e-9);
    }

    @Test
    public void sortear_proporcaoDeBombasRespeitaAChance() {
        Random r = new Random(42);
        int n = 20000, bombas = 0;
        for (int i = 0; i < n; i++) {
            if (JogoRegras.sortear(0, r) == TipoItem.BOMBA) bombas++;
        }
        assertEquals(0.20, bombas / (double) n, 0.02);

        bombas = 0;
        for (int i = 0; i < n; i++) {
            if (JogoRegras.sortear(100000, r) == TipoItem.BOMBA) bombas++;
        }
        assertEquals(0.45, bombas / (double) n, 0.02);
    }

    @Test
    public void sortear_douradasSaoRaras() {
        Random r = new Random(7);
        int n = 20000, douradas = 0, frutas = 0;
        for (int i = 0; i < n; i++) {
            TipoItem t = JogoRegras.sortear(0, r);
            if (t == TipoItem.DOURADA) douradas++;
            if (t == TipoItem.FRUTA || t == TipoItem.DOURADA) frutas++;
        }
        assertEquals(0.05, douradas / (double) frutas, 0.015);
    }

    @Test
    public void dificuldade_alteraQuedaSpawnEBombas() {
        assertTrue(JogoRegras.duracaoQuedaMs(0, Dificuldade.FACIL) > JogoRegras.duracaoQuedaMs(0, Dificuldade.NORMAL));
        assertTrue(JogoRegras.duracaoQuedaMs(0, Dificuldade.DIFICIL) < JogoRegras.duracaoQuedaMs(0, Dificuldade.NORMAL));
        assertTrue(JogoRegras.intervaloSpawnMs(0, Dificuldade.DIFICIL) < JogoRegras.intervaloSpawnMs(0, Dificuldade.FACIL));
        assertEquals(0.10, JogoRegras.chanceBomba(0, Dificuldade.FACIL), 1e-9);
        assertEquals(0.55, JogoRegras.chanceBomba(100000, Dificuldade.DIFICIL), 1e-9);
    }

    @Test
    public void dificuldade_de_textoDesconhecidoViraNormal() {
        assertEquals(Dificuldade.DIFICIL, Dificuldade.de("dificil"));
        assertEquals(Dificuldade.NORMAL, Dificuldade.de(null));
        assertEquals(Dificuldade.NORMAL, Dificuldade.de("xyz"));
    }
}
