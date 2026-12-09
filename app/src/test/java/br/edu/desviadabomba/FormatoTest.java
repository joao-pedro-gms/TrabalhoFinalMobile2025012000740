// Autor: João Pedro Guimarães de Morais e Silva — matrícula 20251012000740
package br.edu.desviadabomba;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class FormatoTest {

    @Test
    public void dataBr_converteIso() {
        assertEquals("09/12/2026 14:30", Formato.dataBr("2026-12-09T14:30:00"));
    }

    @Test
    public void dataBr_valorInvalidoRetornaOriginal() {
        assertEquals("ontem", Formato.dataBr("ontem"));
        assertEquals("", Formato.dataBr(null));
    }
}
