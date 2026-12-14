package com.unir.contatosapp;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements ChamadasAdapter.OnItemClickListener {

    public static final String ACAO_ATUALIZAR_LISTA = "com.example.chamadascontatos.ACAO_ATUALIZAR_LISTA";

    private ChamadaDbHelper dbHelper;
    private ChamadasAdapter adapter;
    private TextView textListaVazia;

    private final BroadcastReceiver atualizacaoReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent != null && ACAO_ATUALIZAR_LISTA.equals(intent.getAction())) {
                carregarLista();
            }
        }
    };

    private final ActivityResultLauncher<String[]> permissaoLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                Boolean telefoneConcedido = result.get(Manifest.permission.READ_PHONE_STATE);
                if (telefoneConcedido == null || !telefoneConcedido) {
                    Toast.makeText(
                            this,
                            "Permissão de estado do telefone necessária para detectar chamadas.",
                            Toast.LENGTH_LONG
                    ).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new ChamadaDbHelper(this);

        RecyclerView recyclerChamadas = findViewById(R.id.recyclerChamadas);
        textListaVazia = findViewById(R.id.textListaVazia);

        recyclerChamadas.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ChamadasAdapter(this);
        recyclerChamadas.setAdapter(adapter);

        verificarPermissoes();
        carregarLista();
    }

    @Override
    protected void onStart() {
        super.onStart();
        IntentFilter filter = new IntentFilter(ACAO_ATUALIZAR_LISTA);
        ContextCompat.registerReceiver(
                this,
                atualizacaoReceiver,
                filter,
                ContextCompat.RECEIVER_NOT_EXPORTED
        );
        carregarLista();
    }

    @Override
    protected void onStop() {
        super.onStop();
        unregisterReceiver(atualizacaoReceiver);
    }

    private void verificarPermissoes() {
        List<String> faltantes = new ArrayList<>();
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_PHONE_STATE)
                != PackageManager.PERMISSION_GRANTED) {
            faltantes.add(Manifest.permission.READ_PHONE_STATE);
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CALL_LOG)
                != PackageManager.PERMISSION_GRANTED) {
            faltantes.add(Manifest.permission.READ_CALL_LOG);
        }
        if (!faltantes.isEmpty()) {
            permissaoLauncher.launch(faltantes.toArray(new String[0]));
        }
    }

    private void carregarLista() {
        List<RegistroChamada> registros = dbHelper.listarChamadas();
        adapter.atualizarDados(registros);
        textListaVazia.setVisibility(registros.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onEditarClick(RegistroChamada registro) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_editar_nome, null);
        TextView textNumeroDialog = dialogView.findViewById(R.id.textNumeroDialog);
        TextInputEditText editTextNome = dialogView.findViewById(R.id.editTextNomeContato);

        textNumeroDialog.setText("Número: " + registro.getNumeroExibicao());
        if (!ChamadaDbHelper.NOME_DESCONHECIDO.equals(registro.getNome())) {
            editTextNome.setText(registro.getNome());
        }

        new AlertDialog.Builder(this)
                .setTitle("Identificar / Editar contato")
                .setView(dialogView)
                .setPositiveButton("Salvar", (dialog, which) -> {
                    String novoNome = editTextNome.getText() != null
                            ? editTextNome.getText().toString()
                            : "";
                    dbHelper.atualizarNome(registro.getId(), novoNome);
                    carregarLista();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    @Override
    public void onExcluirClick(RegistroChamada registro) {
        new AlertDialog.Builder(this)
                .setTitle("Excluir registro")
                .setMessage("Deseja remover " + registro.getNome() + " (" + registro.getNumeroExibicao() + ") da lista?")
                .setPositiveButton("Excluir", (dialog, which) -> {
                    dbHelper.excluirRegistro(registro.getId());
                    carregarLista();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}