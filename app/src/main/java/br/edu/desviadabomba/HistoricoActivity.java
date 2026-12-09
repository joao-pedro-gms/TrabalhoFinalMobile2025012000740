// Autor: João Pedro Guimarães de Morais e Silva — matrícula 20251012000740
package br.edu.desviadabomba;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.List;

/** Histórico de Jogadas: consulta GET /ranking do WebService (vários tipos e filtro de dificuldade). */
public class HistoricoActivity extends AppCompatActivity {

    private static final int LIMITE = 10;

    private final PartidaAdapter adapter = new PartidaAdapter();
    private RecyclerView lista;
    private View estadoCarregando, estadoVazio, estadoErro;
    private TextView txtErro;

    private Ranking ranking = Ranking.MELHORES;
    /** null = todas as dificuldades. */
    private Dificuldade filtro;
    /** Evita que uma resposta antiga sobrescreva a da seleção atual. */
    private int consulta;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historico);
        Janela.aplicarInsets(findViewById(R.id.conteudo));

        lista = findViewById(R.id.lista);
        estadoCarregando = findViewById(R.id.estadoCarregando);
        estadoVazio = findViewById(R.id.estadoVazio);
        estadoErro = findViewById(R.id.estadoErro);
        txtErro = findViewById(R.id.txtErro);

        lista.setLayoutManager(new LinearLayoutManager(this));
        lista.setAdapter(adapter);

        findViewById(R.id.btnVoltar).setOnClickListener(v -> finish());
        findViewById(R.id.btnTentar).setOnClickListener(v -> carregar());

        ChipGroup grupoRanking = findViewById(R.id.grupoRanking);
        for (Ranking r : Ranking.values()) {
            grupoRanking.addView(novoChip(r.rotulo, r, r == ranking));
        }
        grupoRanking.setOnCheckedStateChangeListener((g, ids) -> {
            if (ids.isEmpty()) return;
            ranking = (Ranking) g.findViewById(ids.get(0)).getTag();
            carregar();
        });

        ChipGroup grupoFiltro = findViewById(R.id.grupoFiltro);
        grupoFiltro.addView(novoChip(getString(R.string.filtro_todas), null, true));
        for (Dificuldade d : Dificuldade.values()) {
            grupoFiltro.addView(novoChip(d.rotulo, d, false));
        }
        grupoFiltro.setOnCheckedStateChangeListener((g, ids) -> {
            if (ids.isEmpty()) return;
            filtro = (Dificuldade) g.findViewById(ids.get(0)).getTag();
            carregar();
        });

        carregar();
    }

    private Chip novoChip(String texto, Object tag, boolean marcado) {
        Chip chip = new Chip(this);
        chip.setId(View.generateViewId());
        chip.setText(texto);
        chip.setTag(tag);
        chip.setCheckable(true);
        chip.setChecked(marcado);
        return chip;
    }

    private void carregar() {
        mostrar(estadoCarregando);
        final int minha = ++consulta;
        final Ranking pedido = ranking;
        ApiClient.buscarRanking(pedido, filtro, LIMITE, new ApiClient.Callback<List<LinhaRanking>>() {
            @Override
            public void onSucesso(List<LinhaRanking> linhas) {
                if (isFinishing() || isDestroyed() || minha != consulta) return;
                if (linhas.isEmpty()) {
                    mostrar(estadoVazio);
                    return;
                }
                adapter.setLinhas(linhas, pedido.medalhas);
                mostrar(lista);
                lista.scrollToPosition(0);
            }

            @Override
            public void onErro(String mensagem) {
                if (isFinishing() || isDestroyed() || minha != consulta) return;
                txtErro.setText(mensagem);
                mostrar(estadoErro);
            }
        });
    }

    /** Mostra apenas uma das áreas: lista, carregando, vazio ou erro. */
    private void mostrar(View alvo) {
        View[] todasAreas = {lista, estadoCarregando, estadoVazio, estadoErro};
        for (View v : todasAreas) v.setVisibility(v == alvo ? View.VISIBLE : View.GONE);
    }
}
