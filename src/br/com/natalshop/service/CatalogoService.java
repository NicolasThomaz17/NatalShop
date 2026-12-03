package br.com.natalshop.service;

import br.com.natalshop.model.CategoriaProduto;
import br.com.natalshop.model.Produto;
import br.com.natalshop.pattern.factory.CriadorProduto;
import br.com.natalshop.repository.ProdutoRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class CatalogoService {
    private final ProdutoRepository repository;
    private final List<Produto> produtos;

    public CatalogoService(ProdutoRepository repository) {
        this.repository = repository;
        this.produtos = new ArrayList<>(repository.carregarTodos());
        if (this.produtos.isEmpty()) {
            inicializarCatalogoPadrao();
        }
    }

    private void inicializarCatalogoPadrao() {
        cadastrarProduto("ARV01", "Árvore Pinheiro Imperial 1,80m", CategoriaProduto.ARVORES_NATAL, 249.90, 8);
        cadastrarProduto("ARV02", "Mini Árvore Nevada de Mesa 60cm", CategoriaProduto.ARVORES_NATAL, 79.90, 15);
        cadastrarProduto("ILU01", "Pisca-Pisca 200 LEDs Branco Quente", CategoriaProduto.ILUMINACAO, 45.00, 20);
        cadastrarProduto("ILU02", "Cascata LED Estrelas 3m", CategoriaProduto.ILUMINACAO, 89.90, 12);
        cadastrarProduto("ENF01", "Kit 24 Bolas Vermelhas e Douradas", CategoriaProduto.ENFEITES, 39.90, 25);
        cadastrarProduto("ENF02", "Estrela Ponteira Dourada Vazada", CategoriaProduto.ENFEITES, 29.90, 18);
        cadastrarProduto("ACE01", "Saia para Árvore Veludo Vermelho", CategoriaProduto.ACESSORIOS, 59.90, 10);
        cadastrarProduto("ACE02", "Guirlanda Natalina Decorada 40cm", CategoriaProduto.ACESSORIOS, 69.90, 14);
    }

    public Produto cadastrarProduto(String codigo, String nome, CategoriaProduto categoria, double preco, int estoque) {
        if (buscarPorCodigo(codigo).isPresent()) {
            throw new IllegalArgumentException("Já existe um produto cadastrado com o código: " + codigo.toUpperCase());
        }
        CriadorProduto criador = CriadorProduto.obterCriador(categoria);
        Produto novo = criador.criarProduto(codigo, nome, preco, estoque);
        produtos.add(novo);
        salvarAlteracoes();
        return novo;
    }

    public List<Produto> listarTodos() {
        return Collections.unmodifiableList(produtos);
    }

    public List<Produto> listarPorCategoria(CategoriaProduto categoria) {
        return produtos.stream()
                .filter(p -> p.getCategoria() == categoria)
                .collect(Collectors.toList());
    }

    public Optional<Produto> buscarPorCodigo(String codigo) {
        if (codigo == null) return Optional.empty();
        return produtos.stream()
                .filter(p -> p.getCodigo().equalsIgnoreCase(codigo.trim()))
                .findFirst();
    }

    public void salvarAlteracoes() {
        repository.salvarTodos(produtos);
    }
}