package br.com.natalshop.model;

public class Produto {
    private final String codigo;
    private final String nome;
    private final CategoriaProduto categoria;
    private final double preco;
    private int estoque;

    public Produto(String codigo, String nome, CategoriaProduto categoria, double preco, int estoque) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("Código do produto é obrigatório.");
        }
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome do produto é obrigatório.");
        }
        if (categoria == null) {
            throw new IllegalArgumentException("Categoria do produto é obrigatória.");
        }
        if (preco <= 0) {
            throw new IllegalArgumentException("Preço deve ser maior que zero.");
        }
        if (estoque < 0) {
            throw new IllegalArgumentException("Estoque não pode ser negativo.");
        }

        this.codigo = codigo.trim().toUpperCase();
        this.nome = nome.trim();
        this.categoria = categoria;
        this.preco = preco;
        this.estoque = estoque;
    }

    public void baixarEstoque(int quantidade) {
        if (quantidade <= 0 || quantidade > estoque) {
            throw new IllegalStateException("Estoque insuficiente para o produto: " + nome);
        }
        this.estoque -= quantidade;
    }

    public void reporEstoque(int quantidade) {
        if (quantidade > 0) {
            this.estoque += quantidade;
        }
    }

    public String getCodigo() { return codigo; }
    public String getNome() { return nome; }
    public CategoriaProduto getCategoria() { return categoria; }
    public double getPreco() { return preco; }
    public int getEstoque() { return estoque; }
}