// Autor: João Pedro Guimarães de Morais e Silva — matrícula 20251012000740
package br.edu.desviadabomba;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Cliente HTTP do WebService (POST /partidas e GET /ranking, em JSON).
 * Toda requisição roda em thread de fundo; os callbacks voltam na thread principal.
 * Cada chamada é registrada no Logcat com a tag "API".
 */
public final class ApiClient {
    /** 10.0.2.2 = computador hospedeiro visto de dentro do emulador Android. */
    public static final String BASE_URL = "http://10.0.2.2:8000";
    private static final String TAG = "API";
    private static final int TIMEOUT_MS = 4000;

    public interface Callback<T> {
        void onSucesso(T resultado);

        void onErro(String mensagem);
    }

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static Handler main;

    /** Criado sob demanda para não exigir Looper ao testar parseRanking na JVM. */
    private static synchronized Handler main() {
        if (main == null) main = new Handler(Looper.getMainLooper());
        return main;
    }

    private ApiClient() {}

    /** POST /partidas — registra uma partida. */
    public static void enviarPartida(final Partida partida, final Callback<Partida> callback) {
        EXECUTOR.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    String resposta = requisitar("POST", "/partidas", partida.toJson().toString());
                    entregarSucesso(callback, Partida.fromJson(new JSONObject(resposta)));
                } catch (Exception e) {
                    entregarErro(callback, descreverErro(e));
                }
            }
        });
    }

    /** GET /ranking — consulta um tipo de ranking, opcionalmente filtrado por dificuldade. */
    public static void buscarRanking(final Ranking ranking, final Dificuldade dificuldade,
                                     final int limite, final Callback<List<LinhaRanking>> callback) {
        EXECUTOR.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    String caminho = "/ranking?tipo=" + ranking.tipo + "&limite=" + limite
                            + (dificuldade != null ? "&dificuldade=" + dificuldade.name() : "");
                    entregarSucesso(callback, parseRanking(requisitar("GET", caminho, null), ranking));
                } catch (Exception e) {
                    entregarErro(callback, descreverErro(e));
                }
            }
        });
    }

    /** Converte o JSON de GET /ranking em linhas. Lança JSONException se inválido. */
    static List<LinhaRanking> parseRanking(String json, Ranking ranking) throws JSONException {
        JSONArray array = new JSONArray(json);
        List<LinhaRanking> lista = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            lista.add(LinhaRanking.de(array.getJSONObject(i), ranking));
        }
        return lista;
    }

    private static String requisitar(String metodo, String caminho, String corpo) throws IOException {
        URL url = new URL(BASE_URL + caminho);
        Log.d(TAG, "--> " + metodo + " " + url + (corpo != null ? "\n    corpo: " + corpo : ""));
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        try {
            conn.setRequestMethod(metodo);
            conn.setConnectTimeout(TIMEOUT_MS);
            conn.setReadTimeout(TIMEOUT_MS);
            conn.setRequestProperty("Accept", "application/json");
            if (corpo != null) {
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(corpo.getBytes(StandardCharsets.UTF_8));
                }
            }
            int status = conn.getResponseCode();
            InputStream in = status >= 400 ? conn.getErrorStream() : conn.getInputStream();
            String resposta = in == null ? "" : lerTudo(in);
            Log.d(TAG, "<-- " + status + " " + url + "\n    resposta: " + resposta);
            if (status >= 400) {
                throw new IOException("Servidor respondeu HTTP " + status);
            }
            return resposta;
        } catch (IOException e) {
            Log.e(TAG, "Falha em " + metodo + " " + url + ": " + e);
            throw e;
        } finally {
            conn.disconnect();
        }
    }

    private static String lerTudo(InputStream in) throws IOException {
        try (InputStream entrada = in) {
            ByteArrayOutputStream saida = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int lidos;
            while ((lidos = entrada.read(buffer)) != -1) {
                saida.write(buffer, 0, lidos);
            }
            return saida.toString("UTF-8");
        }
    }

    private static String descreverErro(Exception e) {
        if (e instanceof JSONException) return "Resposta inválida do servidor";
        if (e instanceof IOException && e.getMessage() != null
                && e.getMessage().startsWith("Servidor respondeu")) {
            return e.getMessage();
        }
        return "Servidor indisponível. Verifique se o backend está rodando.";
    }

    private static <T> void entregarSucesso(final Callback<T> cb, final T valor) {
        main().post(new Runnable() {
            @Override
            public void run() {
                cb.onSucesso(valor);
            }
        });
    }

    private static <T> void entregarErro(final Callback<T> cb, final String msg) {
        main().post(new Runnable() {
            @Override
            public void run() {
                cb.onErro(msg);
            }
        });
    }
}
