// Autor: João Pedro Guimarães de Morais e Silva — matrícula 20251012000740
package br.edu.desviadabomba;

import android.view.View;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/** Utilitário de janela: mantém o conteúdo fora das barras do sistema (edge-to-edge). */
public final class Janela {
    private Janela() {}

    /** Soma as barras do sistema ao padding original da view. */
    public static void aplicarInsets(final View view) {
        final int esquerda = view.getPaddingLeft();
        final int topo = view.getPaddingTop();
        final int direita = view.getPaddingRight();
        final int base = view.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> {
            Insets b = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(esquerda + b.left, topo + b.top, direita + b.right, base + b.bottom);
            return insets;
        });
        ViewCompat.requestApplyInsets(view);
    }
}
