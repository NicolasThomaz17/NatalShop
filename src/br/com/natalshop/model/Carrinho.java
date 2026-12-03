package br.com.natalshop.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class Carrinho {
    private final List<ItemCarrinho> itens = new ArrayList<>();

    public void adicionarOuAtualizar(Produto produto, int quantidade) {
        if (produto == null) {
            throw new IllegalArgumentException("Produto inválido.");
        }
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
        }
        if (quantidade > produto.getEstoque()) {
            throw new IllegalStateException(
                "Quantidade solicitada (" + quantidade + ") excede o estoque disponível (" + produto.getEstoque() + ")."
            );
        }

        Optional<ItemCarrinho> existente = buscarItem(produto.getCodigo());
        if (existente.isPresent()) {
            existente.get().setQuantidade(quantidade);
        } else {
            itens.add(new ItemCarrinho(produto, quantidade));
        }
    }

    public void remover(String codigoProduto) {
        if (codigoProduto == null || codigoProduto.isBlank()) {
            throw new IllegalArgumentException("Código do produto é obrigatório.");
        }
        boolean removido = itens.removeIf(i -> i.getProduto().getCodigo().equalsIgnoreCase(codigoProduto.trim()));
        if (!removido) {
            throw new IllegalArgumentException("Produto não encontrado no carrinho.");
        }
    }

    public Optional<ItemCarrinho> buscarItem(String codigoProduto) {
        return itens.stream()
                .filter(i -> i.getProduto().getCodigo().equalsIgnoreCase(codigoProduto.trim()))
                .findFirst();
    }

    public double calcularSubtotal() {
        return itens.stream().mapToDouble(ItemCarrinho::getSubtotal).sum();
    }

    public boolean isVazio() {
        return itens.isEmpty();
    }

    public void limpar() {
        itens.clear();
    }

    public List<ItemCarrinho> getItens() {
        return Collections.unmodifiableList(itens);
    }
}