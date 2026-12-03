package br.com.natalshop.model;

public class Cliente {
    private final String nome;

    public Cliente(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome do cliente é obrigatório.");
        }
        this.nome = nome;
    }

    public String getNome() {
        return nome;
    }
}