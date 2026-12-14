package com.unir.contatosapp;

public class RegistroChamada {
    private final long id;
    private final String numeroChave;
    private final String numeroExibicao;
    private String nome;
    private int quantidadeLigacoes;

    public RegistroChamada(long id, String numeroChave, String numeroExibicao, String nome, int quantidadeLigacoes) {
        this.id = id;
        this.numeroChave = numeroChave;
        this.numeroExibicao = numeroExibicao;
        this.nome = nome;
        this.quantidadeLigacoes = quantidadeLigacoes;
    }

    public long getId() {
        return id;
    }

    public String getNumeroChave() {
        return numeroChave;
    }

    public String getNumeroExibicao() {
        return numeroExibicao;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public int getQuantidadeLigacoes() {
        return quantidadeLigacoes;
    }

    public void setQuantidadeLigacoes(int quantidadeLigacoes) {
        this.quantidadeLigacoes = quantidadeLigacoes;
    }
}