// Autor: João Pedro Guimarães de Morais e Silva — matrícula 20251012000740
package br.edu.desviadabomba;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Formatação de datas entre o contrato do WebService (ISO) e a tela (pt-BR). */
public final class Formato {
    public static final String PADRAO_ISO = "yyyy-MM-dd'T'HH:mm:ss";

    private Formato() {}

    /** Data/hora atual no formato do contrato JSON. */
    public static String agoraIso() {
        return new SimpleDateFormat(PADRAO_ISO, Locale.US).format(new Date());
    }

    /** "2026-12-09T14:30:00" -> "09/12/2026 14:30". Entrada inválida volta como veio. */
    public static String dataBr(String iso) {
        if (iso == null) return "";
        try {
            Date d = new SimpleDateFormat(PADRAO_ISO, Locale.US).parse(iso);
            return new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US).format(d);
        } catch (ParseException e) {
            return iso;
        }
    }
}
