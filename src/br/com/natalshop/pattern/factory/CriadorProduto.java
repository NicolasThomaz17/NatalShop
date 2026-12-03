package br.com.natalshop.pattern.factory;

import br.com.natalshop.model.CategoriaProduto;
import br.com.natalshop.model.Produto;

public abstract class CriadorProduto {
    public abstract Produto criarProduto(String codigo, String nome, double preco, int estoque);

    public static CriadorProduto obterCriador(CategoriaProduto categoria) {
        return switch (categoria) {
            case ARVORES_NATAL -> new CriadorArvoreNatal();
            case ILUMINACAO -> new CriadorIluminacao();
            case ENFEITES -> new CriadorEnfeite();
            case ACESSORIOS -> new CriadorAcessorio();
        };
    }
}