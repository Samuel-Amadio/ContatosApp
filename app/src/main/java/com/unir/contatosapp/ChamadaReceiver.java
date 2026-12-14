package com.unir.contatosapp;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.telephony.TelephonyManager;

public class ChamadaReceiver extends BroadcastReceiver {

    private static String ultimoNumeroRegistrado = null;
    private static long ultimoTimestampRegistro = 0L;
    private static final long JANELA_ANTI_DUPLICIDADE_MS = 3000L;

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || !TelephonyManager.ACTION_PHONE_STATE_CHANGED.equals(intent.getAction())) {
            return;
        }

        String state = intent.getStringExtra(TelephonyManager.EXTRA_STATE);
        if (!TelephonyManager.EXTRA_STATE_RINGING.equals(state)) {
            return;
        }

        String numero = intent.getStringExtra(TelephonyManager.EXTRA_INCOMING_NUMBER);
        if (numero == null || numero.trim().isEmpty()) {
            return;
        }

        String chave = ChamadaDbHelper.normalizarNumero(numero);
        long agora = System.currentTimeMillis();


        if (chave.equals(ultimoNumeroRegistrado) && (agora - ultimoTimestampRegistro) < JANELA_ANTI_DUPLICIDADE_MS) {
            return;
        }

        ultimoNumeroRegistrado = chave;
        ultimoTimestampRegistro = agora;

        ChamadaDbHelper dbHelper = new ChamadaDbHelper(context.getApplicationContext());
        dbHelper.registrarChamadaRecebida(numero);

        // Notifica a MainActivity caso esteja aberta para atualizar a tela na hora
        Intent atualizacaoIntent = new Intent(MainActivity.ACAO_ATUALIZAR_LISTA);
        atualizacaoIntent.setPackage(context.getPackageName());
        context.sendBroadcast(atualizacaoIntent);
    }
}