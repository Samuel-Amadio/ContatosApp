package com.unir.contatosapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class ChamadaDbHelper extends SQLiteOpenHelper {

    public static final String NOME_DESCONHECIDO = "Desconhecido";
    private static final String DB_NAME = "chamadas_contatos.db";
    private static final int DB_VERSION = 1;

    private static final String TABELA_CHAMADAS = "chamadas";
    private static final String COL_ID = "id";
    private static final String COL_NUMERO_CHAVE = "numero_chave";
    private static final String COL_NUMERO_EXIBICAO = "numero_exibicao";
    private static final String COL_NOME = "nome";
    private static final String COL_QUANTIDADE = "quantidade_ligacoes";

    public ChamadaDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE " + TABELA_CHAMADAS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_NUMERO_CHAVE + " TEXT NOT NULL UNIQUE, "
                + COL_NUMERO_EXIBICAO + " TEXT NOT NULL, "
                + COL_NOME + " TEXT NOT NULL, "
                + COL_QUANTIDADE + " INTEGER NOT NULL DEFAULT 1"
                + ")";
        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABELA_CHAMADAS);
        onCreate(db);
    }

    public static String normalizarNumero(String numeroOriginal) {
        if (numeroOriginal == null) return "";
        return numeroOriginal.replaceAll("[^0-9+]", "").trim();
    }

    public void registrarChamadaRecebida(String numeroRecebido) {
        String chave = normalizarNumero(numeroRecebido);
        if (chave.isEmpty()) return;

        String exibicao = numeroRecebido.trim();
        SQLiteDatabase db = getWritableDatabase();

        Cursor cursor = db.query(
                TABELA_CHAMADAS,
                new String[]{COL_ID, COL_QUANTIDADE, COL_NUMERO_EXIBICAO},
                COL_NUMERO_CHAVE + " = ?",
                new String[]{chave},
                null,
                null,
                null
        );

        try {
            if (cursor.moveToFirst()) {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID));
                int qtdAtual = cursor.getInt(cursor.getColumnIndexOrThrow(COL_QUANTIDADE));

                ContentValues values = new ContentValues();
                values.put(COL_QUANTIDADE, qtdAtual + 1);
                values.put(COL_NUMERO_EXIBICAO, exibicao);

                db.update(TABELA_CHAMADAS, values, COL_ID + " = ?", new String[]{String.valueOf(id)});
            } else {
                ContentValues values = new ContentValues();
                values.put(COL_NUMERO_CHAVE, chave);
                values.put(COL_NUMERO_EXIBICAO, exibicao);
                values.put(COL_NOME, NOME_DESCONHECIDO);
                values.put(COL_QUANTIDADE, 1);

                db.insertWithOnConflict(TABELA_CHAMADAS, null, values, SQLiteDatabase.CONFLICT_IGNORE);
            }
        } finally {
            cursor.close();
        }
    }

    public List<RegistroChamada> listarChamadas() {
        List<RegistroChamada> lista = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(
                TABELA_CHAMADAS,
                null,
                null,
                null,
                null,
                null,
                COL_ID + " DESC"
        );

        try {
            while (cursor.moveToNext()) {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID));
                String numeroChave = cursor.getString(cursor.getColumnIndexOrThrow(COL_NUMERO_CHAVE));
                String numeroExibicao = cursor.getString(cursor.getColumnIndexOrThrow(COL_NUMERO_EXIBICAO));
                String nome = cursor.getString(cursor.getColumnIndexOrThrow(COL_NOME));
                int quantidade = cursor.getInt(cursor.getColumnIndexOrThrow(COL_QUANTIDADE));

                lista.add(new RegistroChamada(id, numeroChave, numeroExibicao, nome, quantidade));
            }
        } finally {
            cursor.close();
        }

        return lista;
    }

    public void atualizarNome(long id, String novoNome) {
        String nomeTratado = (novoNome == null || novoNome.trim().isEmpty())
                ? NOME_DESCONHECIDO
                : novoNome.trim();

        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_NOME, nomeTratado);

        db.update(TABELA_CHAMADAS, values, COL_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public void excluirRegistro(long id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABELA_CHAMADAS, COL_ID + " = ?", new String[]{String.valueOf(id)});
    }
}