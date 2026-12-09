// Autor: João Pedro Guimarães de Morais e Silva — matrícula 20251012000740
package br.edu.desviadabomba;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.TextView;

import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;

/** Tela inicial: identidade do jogo, recorde local e navegação. */
public class MainActivity extends AppCompatActivity {

    /** Android 17 (API 37)+ exige esta permissão para acessar servidores na rede local. */
    private static final String PERMISSAO_REDE_LOCAL = "android.permission.ACCESS_LOCAL_NETWORK";

    private RecordeStore store;
    private TextView txtRecorde;
    private TextInputEditText edtApelido;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        store = new RecordeStore(this);
        txtRecorde = findViewById(R.id.txtRecorde);
        edtApelido = findViewById(R.id.edtApelido);

        findViewById(R.id.btnNovaPartida).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                salvarApelido();
                startActivity(new Intent(MainActivity.this, GameActivity.class));
            }
        });
        findViewById(R.id.btnHistorico).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                salvarApelido();
                startActivity(new Intent(MainActivity.this, HistoricoActivity.class));
            }
        });

        configurarOpcoes();
        pedirPermissaoRedeLocal();

        String salvo = store.getApelido();
        edtApelido.setText(RecordeStore.APELIDO_PADRAO.equals(salvo) ? "" : salvo);
    }

    /** Chips de tempo e dificuldade: a escolha é salva e usada pela próxima partida. */
    private void configurarOpcoes() {
        ChipGroup grupoTempo = findViewById(R.id.grupoTempo);
        for (int segundos : JogoRegras.DURACOES_S) {
            Chip chip = novoChip(getString(R.string.tempo_chip, segundos));
            chip.setTag(segundos);
            grupoTempo.addView(chip);
            if (segundos == store.getTempoLimite()) chip.setChecked(true);
        }
        grupoTempo.setOnCheckedStateChangeListener((g, ids) -> {
            if (ids.isEmpty()) return;
            store.setTempoLimite((Integer) g.findViewById(ids.get(0)).getTag());
        });

        ChipGroup grupoDif = findViewById(R.id.grupoDificuldade);
        for (Dificuldade d : Dificuldade.values()) {
            Chip chip = novoChip(d.rotulo);
            chip.setTag(d);
            grupoDif.addView(chip);
            if (d == store.getDificuldade()) chip.setChecked(true);
        }
        grupoDif.setOnCheckedStateChangeListener((g, ids) -> {
            if (ids.isEmpty()) return;
            store.setDificuldade((Dificuldade) g.findViewById(ids.get(0)).getTag());
        });
    }

    private Chip novoChip(String texto) {
        Chip chip = new Chip(this);
        chip.setId(View.generateViewId());
        chip.setText(texto);
        chip.setCheckable(true);
        return chip;
    }

    /** Sem a permissão o jogo funciona offline; apenas o envio/consulta ao servidor falha. */
    private void pedirPermissaoRedeLocal() {
        if (Build.VERSION.SDK_INT < 37) return;
        if (checkSelfPermission(PERMISSAO_REDE_LOCAL) == PackageManager.PERMISSION_GRANTED) return;
        registerForActivityResult(new ActivityResultContracts.RequestPermission(), concedida -> { })
                .launch(PERMISSAO_REDE_LOCAL);
    }

    @Override
    protected void onResume() {
        super.onResume();
        txtRecorde.setText(getString(R.string.recorde_valor, store.getRecorde()));
    }

    @Override
    protected void onPause() {
        super.onPause();
        salvarApelido();
    }

    private void salvarApelido() {
        CharSequence texto = edtApelido.getText();
        store.setApelido(texto == null ? "" : texto.toString());
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(edtApelido.getWindowToken(), 0);
    }
}
