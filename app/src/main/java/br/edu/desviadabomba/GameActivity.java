// Autor: João Pedro Guimarães de Morais e Silva — matrícula 20251012000740
package br.edu.desviadabomba;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.annotation.SuppressLint;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.LayoutInflater;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Partida do Desvia da Bomba: frutas e bombas caem na arena.
 * Tocar frutas pontua; tocar bomba custa uma vida. A partida acaba com o tempo ou as vidas.
 */
public class GameActivity extends AppCompatActivity {

    private enum Fase { CONTAGEM, JOGANDO, PAUSADO, FIM }

    private static final String[] FRUTAS = {"🍎", "🍌", "🍇", "🍉", "🍊", "🍓", "🍍", "🍒"};
    private static final String FRUTA_DOURADA = "🍋";
    private static final String BOMBA = "💣";

    /** Item em queda: guarda a view, a animação e se já foi tocado. */
    private static final class ItemQueda {
        final TextView view;
        final TipoItem tipo;
        ObjectAnimator animador;
        boolean consumido;

        ItemQueda(TextView view, TipoItem tipo) {
            this.view = view;
            this.tipo = tipo;
        }
    }

    private final Random random = new Random();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final List<ItemQueda> itens = new ArrayList<>();

    private RecordeStore store;
    private Sons sons;
    private Dificuldade dificuldade;
    private long duracaoMs;
    private FrameLayout arena;
    private TextView txtPontos, txtTempo, txtVidas, txtContagem;
    private LinearProgressIndicator barraTempo;
    private View flash;

    private Fase fase = Fase.CONTAGEM;
    private int pontos;
    private int vidas;
    private long restanteMs;
    private CountDownTimer timer;
    private float densidade;

    private AlertDialog dialogoDesistir;
    private AlertDialog dialogoFim;
    private View viewFim;
    /** 0 = enviando, 1 = enviado, 2 = falhou. */
    private int estadoEnvio;

    private final Runnable spawn = new Runnable() {
        @Override
        public void run() {
            if (fase != Fase.JOGANDO) return;
            soltarItem();
            handler.postDelayed(this, JogoRegras.intervaloSpawnMs(pontos, dificuldade));
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);
        Janela.aplicarInsets(findViewById(R.id.conteudo));

        store = new RecordeStore(this);
        sons = new Sons(this);
        dificuldade = store.getDificuldade();
        duracaoMs = store.getTempoLimite() * 1000L;
        densidade = getResources().getDisplayMetrics().density;
        arena = findViewById(R.id.arena);
        txtPontos = findViewById(R.id.txtPontos);
        txtTempo = findViewById(R.id.txtTempo);
        txtVidas = findViewById(R.id.txtVidas);
        txtContagem = findViewById(R.id.txtContagem);
        barraTempo = findViewById(R.id.barraTempo);
        flash = findViewById(R.id.flash);

        findViewById(R.id.btnDesistir).setOnClickListener(v -> aoDesistir());
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                aoDesistir();
            }
        });

        // espera a arena ser medida antes de começar
        arena.post(this::novaPartida);
    }

    // ---------------------------------------------------------------- ciclo da partida

    private void novaPartida() {
        limparArena();
        pontos = 0;
        vidas = JogoRegras.VIDAS_INICIAIS;
        restanteMs = duracaoMs;
        estadoEnvio = 0;
        atualizarPontos(false);
        atualizarVidas();
        atualizarTempo();
        fase = Fase.CONTAGEM;
        contagem(3);
    }

    private void contagem(final int passo) {
        if (fase != Fase.CONTAGEM) return;
        if (passo > 0) sons.contagem(); else sons.ja();
        txtContagem.setText(passo > 0 ? String.valueOf(passo) : getString(R.string.contagem_ja));
        txtContagem.setVisibility(View.VISIBLE);
        txtContagem.setScaleX(1.8f);
        txtContagem.setScaleY(1.8f);
        txtContagem.setAlpha(0f);
        txtContagem.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(350).start();
        handler.postDelayed(() -> {
            if (passo > 0) {
                contagem(passo - 1);
            } else {
                txtContagem.setVisibility(View.GONE);
                iniciarJogo();
            }
        }, passo > 0 ? 800 : 500);
    }

    private void iniciarJogo() {
        fase = Fase.JOGANDO;
        iniciarTimer();
        handler.post(spawn);
    }

    private void iniciarTimer() {
        timer = new CountDownTimer(restanteMs, 100) {
            @Override
            public void onTick(long ms) {
                restanteMs = ms;
                atualizarTempo();
            }

            @Override
            public void onFinish() {
                restanteMs = 0;
                atualizarTempo();
                encerrar(true);
            }
        }.start();
    }

    private void pausar() {
        if (fase != Fase.JOGANDO) return;
        fase = Fase.PAUSADO;
        if (timer != null) timer.cancel();
        handler.removeCallbacks(spawn);
        for (ItemQueda item : itens) item.animador.pause();
    }

    private void retomar() {
        if (fase != Fase.PAUSADO) return;
        fase = Fase.JOGANDO;
        iniciarTimer();
        for (ItemQueda item : itens) item.animador.resume();
        handler.postDelayed(spawn, 400);
    }

    private void aoDesistir() {
        if (fase == Fase.CONTAGEM) {
            descartarEFechar();
        } else if (fase == Fase.JOGANDO) {
            pausar();
            dialogoDesistir = new MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.desistir_titulo)
                    .setMessage(R.string.desistir_msg)
                    .setPositiveButton(R.string.sim_desistir, (d, w) -> descartarEFechar())
                    .setNegativeButton(R.string.continuar, (d, w) -> retomar())
                    .setOnCancelListener(d -> retomar())
                    .show();
        }
    }

    /** Sai sem registrar a partida (desistência ou saída da tela). */
    private void descartarEFechar() {
        fase = Fase.FIM;
        pararTudo();
        finish();
    }

    private void pararTudo() {
        if (timer != null) timer.cancel();
        handler.removeCallbacksAndMessages(null);
        limparArena();
    }

    private void limparArena() {
        for (ItemQueda item : new ArrayList<>(itens)) {
            item.consumido = true;
            item.animador.cancel();
        }
        itens.clear();
        arena.removeAllViews();
    }

    /** Fim normal da partida: salva o recorde local, envia ao WebService e mostra o resultado. */
    private void encerrar(boolean porTempo) {
        if (fase == Fase.FIM) return;
        fase = Fase.FIM;
        if (timer != null) timer.cancel();
        handler.removeCallbacksAndMessages(null);
        for (ItemQueda item : new ArrayList<>(itens)) {
            item.consumido = true;
            item.animador.cancel();
        }
        itens.clear();

        final boolean novoRecorde = store.registrarPontuacao(pontos);
        if (novoRecorde) sons.vitoria(); else sons.fim();
        int duracao = (int) Math.round((duracaoMs - restanteMs) / 1000.0);
        Partida partida = new Partida(store.getApelido(), Formato.agoraIso(), pontos, duracao, novoRecorde,
                dificuldade.name(), (int) (duracaoMs / 1000));
        estadoEnvio = 0;
        ApiClient.enviarPartida(partida, new ApiClient.Callback<Partida>() {
            @Override
            public void onSucesso(Partida resultado) {
                estadoEnvio = 1;
                atualizarEnvio();
            }

            @Override
            public void onErro(String mensagem) {
                estadoEnvio = 2;
                atualizarEnvio();
            }
        });

        // pequeno atraso para o jogador ver a última explosão antes do diálogo
        handler.postDelayed(() -> {
            arena.removeAllViews();
            mostrarFim(porTempo, novoRecorde);
        }, porTempo ? 200 : 700);
    }

    @SuppressLint("InflateParams") // view de AlertDialog não tem pai de layout
    private void mostrarFim(boolean porTempo, boolean novoRecorde) {
        if (isFinishing() || isDestroyed()) return;
        viewFim = LayoutInflater.from(this).inflate(R.layout.dialog_fim, null);
        ((TextView) viewFim.findViewById(R.id.txtMotivo)).setText(
                porTempo ? R.string.fim_motivo_tempo : R.string.fim_motivo_vidas);
        ((TextView) viewFim.findViewById(R.id.txtPontosFinal)).setText(String.valueOf(pontos));
        TextView recorde = viewFim.findViewById(R.id.txtRecordeLinha);
        if (novoRecorde) {
            recorde.setText(R.string.fim_novo_recorde);
            recorde.setTextColor(ContextCompat.getColor(this, R.color.ouro));
        } else {
            recorde.setText(getResources().getQuantityString(
                    R.plurals.fim_recorde_atual, store.getRecorde(), store.getRecorde()));
        }
        atualizarEnvio();

        dialogoFim = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.fim_titulo)
                .setView(viewFim)
                .setCancelable(false)
                .setPositiveButton(R.string.jogar_novamente, (d, w) -> {
                    viewFim = null;
                    novaPartida();
                })
                .setNegativeButton(R.string.inicio, (d, w) -> finish())
                .show();
    }

    private void atualizarEnvio() {
        if (viewFim == null) return;
        TextView txt = viewFim.findViewById(R.id.txtEnvio);
        int cor = R.color.texto_suave;
        int texto = R.string.envio_enviando;
        if (estadoEnvio == 1) {
            texto = R.string.envio_ok;
            cor = R.color.sucesso;
        } else if (estadoEnvio == 2) {
            texto = R.string.envio_falha;
            cor = R.color.ouro;
        }
        txt.setText(texto);
        txt.setTextColor(ContextCompat.getColor(this, cor));
    }

    // ---------------------------------------------------------------- itens

    private int dp(int valor) {
        return Math.round(valor * densidade);
    }

    private void soltarItem() {
        int largura = arena.getWidth();
        int altura = arena.getHeight();
        if (largura == 0 || altura == 0) return;

        TipoItem tipo = JogoRegras.sortear(pontos, random, dificuldade);
        final int tamanho = dp(72);
        TextView view = new TextView(this);
        view.setLayoutParams(new FrameLayout.LayoutParams(tamanho, tamanho));
        view.setGravity(Gravity.CENTER);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 40);
        view.setIncludeFontPadding(false);
        switch (tipo) {
            case BOMBA:
                view.setText(BOMBA);
                view.setContentDescription(getString(R.string.desc_bomba));
                break;
            case DOURADA:
                view.setText(FRUTA_DOURADA);
                view.setShadowLayer(dp(14), 0, 0, ContextCompat.getColor(this, R.color.ouro));
                view.setContentDescription(getString(R.string.desc_fruta_dourada));
                break;
            default:
                view.setText(FRUTAS[random.nextInt(FRUTAS.length)]);
                view.setContentDescription(getString(R.string.desc_fruta));
        }
        view.setX(random.nextInt(Math.max(1, largura - tamanho)));
        view.setTranslationY(-tamanho);

        final ItemQueda item = new ItemQueda(view, tipo);
        float giro = (random.nextBoolean() ? 1 : -1) * (20 + random.nextInt(50));
        item.animador = ObjectAnimator.ofPropertyValuesHolder(view,
                PropertyValuesHolder.ofFloat(View.TRANSLATION_Y, -tamanho, altura),
                PropertyValuesHolder.ofFloat(View.ROTATION, 0f, giro));
        item.animador.setInterpolator(new LinearInterpolator());
        item.animador.setDuration(JogoRegras.duracaoQuedaMs(pontos, dificuldade));
        item.animador.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                itens.remove(item);
                // saiu da tela sem ser tocado: some sem penalidade
                if (!item.consumido) arena.removeView(item.view);
            }
        });
        view.setOnClickListener(v -> aoTocar(item));

        itens.add(item);
        arena.addView(view);
        item.animador.start();
    }

    private void aoTocar(ItemQueda item) {
        if (fase != Fase.JOGANDO || item.consumido) return;
        item.consumido = true;
        item.animador.cancel();
        itens.remove(item);
        final TextView view = item.view;
        view.setOnClickListener(null);

        if (item.tipo == TipoItem.BOMBA) {
            vidas--;
            sons.bomba();
            view.setText("💥");
            view.animate().scaleX(2.2f).scaleY(2.2f).alpha(0f).setDuration(380)
                    .withEndAction(() -> arena.removeView(view)).start();
            view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            tremer();
            piscarVermelho();
            atualizarVidas();
            if (vidas <= 0) encerrar(false);
        } else {
            int ganho = JogoRegras.valor(item.tipo);
            if (item.tipo == TipoItem.DOURADA) sons.dourada(); else sons.fruta();
            pontos += ganho;
            atualizarPontos(true);
            mostrarGanho(view, ganho, item.tipo == TipoItem.DOURADA);
            view.animate().scaleX(1.7f).scaleY(1.7f).alpha(0f).setDuration(200)
                    .withEndAction(() -> arena.removeView(view)).start();
        }
    }

    /** Texto "+10" que sobe e desaparece na posição do item tocado. */
    private void mostrarGanho(View origem, int ganho, boolean dourado) {
        final TextView t = new TextView(this);
        t.setText(getString(R.string.ganho_pontos, ganho));
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, dourado ? 30 : 24);
        t.setTypeface(t.getTypeface(), android.graphics.Typeface.BOLD);
        t.setTextColor(ContextCompat.getColor(this, dourado ? R.color.ouro : R.color.sucesso));
        t.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT));
        t.setX(origem.getX() + dp(14));
        t.setY(origem.getY() + origem.getTranslationY() + dp(10));
        arena.addView(t);
        t.animate().translationYBy(-dp(90)).alpha(0f).setDuration(700)
                .withEndAction(() -> arena.removeView(t)).start();
    }

    // ---------------------------------------------------------------- efeitos e HUD

    private void tremer() {
        ObjectAnimator.ofFloat(arena, View.TRANSLATION_X, 0, -24, 24, -16, 16, -8, 8, 0)
                .setDuration(380).start();
    }

    private void piscarVermelho() {
        flash.animate().cancel();
        flash.setAlpha(1f);
        flash.animate().alpha(0f).setDuration(380).start();
    }

    private void atualizarPontos(boolean pulso) {
        txtPontos.setText(String.valueOf(pontos));
        if (pulso) {
            txtPontos.animate().cancel();
            txtPontos.setScaleX(1f);
            txtPontos.setScaleY(1f);
            txtPontos.animate().scaleX(1.3f).scaleY(1.3f).setDuration(70)
                    .withEndAction(() -> txtPontos.animate().scaleX(1f).scaleY(1f).setDuration(120))
                    .start();
        }
    }

    private void atualizarVidas() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < JogoRegras.VIDAS_INICIAIS; i++) sb.append(i < vidas ? "❤️" : "🖤");
        txtVidas.setText(sb.toString());
        txtVidas.setContentDescription(getResources().getQuantityString(R.plurals.desc_vidas, vidas, vidas));
    }

    private void atualizarTempo() {
        int segundos = (int) Math.ceil(restanteMs / 1000.0);
        txtTempo.setText(String.valueOf(segundos));
        txtTempo.setTextColor(ContextCompat.getColor(this,
                segundos <= 10 ? R.color.perigo : R.color.texto));
        barraTempo.setProgressCompat((int) restanteMs, false);
    }

    // ---------------------------------------------------------------- ciclo de vida

    @Override
    protected void onPause() {
        super.onPause();
        // sair da tela durante a partida a descarta (regra do jogo)
        if (fase == Fase.CONTAGEM || fase == Fase.JOGANDO || fase == Fase.PAUSADO) {
            descartarEFechar();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null) timer.cancel();
        handler.removeCallbacksAndMessages(null);
        for (ItemQueda item : new ArrayList<>(itens)) {
            item.consumido = true;
            item.animador.cancel();
        }
        if (dialogoDesistir != null && dialogoDesistir.isShowing()) dialogoDesistir.dismiss();
        if (dialogoFim != null && dialogoFim.isShowing()) dialogoFim.dismiss();
        viewFim = null;
        sons.liberar();
    }
}
