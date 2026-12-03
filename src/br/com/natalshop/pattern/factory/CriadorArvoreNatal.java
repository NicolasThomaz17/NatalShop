package br.com.natalshop.pattern.factory;

import br.com.natalshop.model.CategoriaProduto;
import br.com.natalshop.model.Produto;

public class CriadorArvoreNatal extends CriadorProduto {
    @Override
    public Produto criarProduto(String codigo, String nome, double preco, int estoque) {
        return new Produto(codigo, nome, CategoriaProduto.ARVORES_NATAL, preco, estoque);
    }
}