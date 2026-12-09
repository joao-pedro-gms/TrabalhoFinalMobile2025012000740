// Autor: João Pedro Guimarães de Morais e Silva — matrícula 20251012000740
package br.edu.desviadabomba;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/** Lista de linhas do ranking; as três maiores pontuações recebem medalha e destaque. */
public class PartidaAdapter extends RecyclerView.Adapter<PartidaAdapter.Holder> {

    private static final String[] MEDALHAS = {"🥇", "🥈", "🥉"};
    private static final int[] COR_BORDA = {R.color.ouro, R.color.prata, R.color.bronze};
    private static final int[] COR_FUNDO = {R.color.ouro_fundo, R.color.prata_fundo, R.color.bronze_fundo};

    private List<LinhaRanking> linhas = new ArrayList<>();
    private boolean medalhas;

    @SuppressLint("NotifyDataSetChanged") // a lista inteira é trocada a cada consulta
    public void setLinhas(List<LinhaRanking> novas, boolean comMedalhas) {
        linhas = new ArrayList<>(novas);
        medalhas = comMedalhas;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup pai, int tipo) {
        View v = LayoutInflater.from(pai.getContext()).inflate(R.layout.item_partida, pai, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int posicao) {
        Context ctx = h.itemView.getContext();
        LinhaRanking p = linhas.get(posicao);
        int rank = medalhas && posicao < 3 ? posicao : -1;

        h.txtPosicao.setText(rank >= 0 ? MEDALHAS[rank] : String.valueOf(posicao + 1));
        h.txtPosicao.setTextSize(rank >= 0 ? 28 : 18);
        h.txtJogador.setText(p.recorde
                ? ctx.getString(R.string.item_jogador_recorde, p.titulo)
                : p.titulo);
        h.txtDetalhe.setText(p.detalhe);
        h.txtUnidade.setText(p.unidade);
        h.txtPontos.setText(p.valor);
        h.txtPontos.setTextColor(ContextCompat.getColor(ctx,
                rank >= 0 ? COR_BORDA[rank] : R.color.texto));

        GradientDrawable fundo = new GradientDrawable();
        fundo.setCornerRadius(18 * ctx.getResources().getDisplayMetrics().density);
        if (rank >= 0) {
            fundo.setColor(ContextCompat.getColor(ctx, COR_FUNDO[rank]));
            fundo.setStroke(Math.round(2 * ctx.getResources().getDisplayMetrics().density),
                    ContextCompat.getColor(ctx, COR_BORDA[rank]));
        } else {
            fundo.setColor(ContextCompat.getColor(ctx, R.color.superficie));
            fundo.setStroke(Math.round(ctx.getResources().getDisplayMetrics().density),
                    ContextCompat.getColor(ctx, R.color.superficie_alta));
        }
        h.itemView.setBackground(fundo);
    }

    @Override
    public int getItemCount() {
        return linhas.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView txtPosicao, txtJogador, txtDetalhe, txtPontos, txtUnidade;

        Holder(View v) {
            super(v);
            txtPosicao = v.findViewById(R.id.txtPosicao);
            txtJogador = v.findViewById(R.id.txtJogador);
            txtDetalhe = v.findViewById(R.id.txtDetalhe);
            txtPontos = v.findViewById(R.id.txtPontos);
            txtUnidade = v.findViewById(R.id.txtUnidade);
        }
    }
}
