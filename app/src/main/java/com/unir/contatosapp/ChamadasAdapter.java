package com.unir.contatosapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class ChamadasAdapter extends RecyclerView.Adapter<ChamadasAdapter.ChamadaViewHolder> {

    public interface OnItemClickListener {
        void onEditarClick(RegistroChamada registro);
        void onExcluirClick(RegistroChamada registro);
    }

    private final List<RegistroChamada> itens = new ArrayList<>();
    private final OnItemClickListener listener;

    public ChamadasAdapter(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void atualizarDados(List<RegistroChamada> novosItens) {
        itens.clear();
        if (novosItens != null) {
            itens.addAll(novosItens);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ChamadaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_chamada, parent, false);
        return new ChamadaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChamadaViewHolder holder, int position) {
        RegistroChamada registro = itens.get(position);

        holder.textNomeContato.setText(registro.getNome());
        holder.textNumeroTelefone.setText(registro.getNumeroExibicao());

        int qtd = registro.getQuantidadeLigacoes();
        String textoQtd = qtd == 1 ? "1 ligação" : qtd + " ligações";
        holder.textQuantidadeLigacoes.setText(textoQtd);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditarClick(registro);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) {
                listener.onExcluirClick(registro);
            }
            return true;
        });

        holder.buttonExcluir.setOnClickListener(v -> {
            if (listener != null) {
                listener.onExcluirClick(registro);
            }
        });
    }

    @Override
    public int getItemCount() {
        return itens.size();
    }

    static class ChamadaViewHolder extends RecyclerView.ViewHolder {
        final TextView textNomeContato;
        final TextView textNumeroTelefone;
        final TextView textQuantidadeLigacoes;
        final ImageButton buttonExcluir;

        ChamadaViewHolder(@NonNull View itemView) {
            super(itemView);
            textNomeContato = itemView.findViewById(R.id.textNomeContato);
            textNumeroTelefone = itemView.findViewById(R.id.textNumeroTelefone);
            textQuantidadeLigacoes = itemView.findViewById(R.id.textQuantidadeLigacoes);
            buttonExcluir = itemView.findViewById(R.id.buttonExcluir);
        }
    }
}