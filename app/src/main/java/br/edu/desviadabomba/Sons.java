// Autor: João Pedro Guimarães de Morais e Silva — matrícula 20251012000740
package br.edu.desviadabomba;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;

/** Efeitos sonoros (gerados com a API da ElevenLabs, ver tools/gerar_sons.py) via SoundPool. */
public final class Sons {
    private final SoundPool pool;
    private final int fruta, dourada, bomba, contagem, ja, vitoria, fim;

    public Sons(Context contexto) {
        pool = new SoundPool.Builder()
                .setMaxStreams(6)
                .setAudioAttributes(new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build())
                .build();
        Context app = contexto.getApplicationContext();
        fruta = pool.load(app, R.raw.som_fruta, 1);
        dourada = pool.load(app, R.raw.som_dourada, 1);
        bomba = pool.load(app, R.raw.som_bomba, 1);
        contagem = pool.load(app, R.raw.som_contagem, 1);
        ja = pool.load(app, R.raw.som_ja, 1);
        vitoria = pool.load(app, R.raw.som_vitoria, 1);
        fim = pool.load(app, R.raw.som_fim, 1);
    }

    private void tocar(int id) {
        pool.play(id, 1f, 1f, 1, 0, 1f);
    }

    public void fruta() { tocar(fruta); }
    public void dourada() { tocar(dourada); }
    public void bomba() { tocar(bomba); }
    public void contagem() { tocar(contagem); }
    public void ja() { tocar(ja); }
    public void vitoria() { tocar(vitoria); }
    public void fim() { tocar(fim); }

    public void liberar() {
        pool.release();
    }
}
