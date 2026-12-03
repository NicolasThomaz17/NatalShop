package br.com.natalshop.service;

import br.com.natalshop.model.ItemCarrinho;
import java.util.List;

public class EstoqueService {
    private final CatalogoService catalogoService;

    public EstoqueService(CatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    public void validarDisponibilidade(List<ItemCarrinho> itens) {
        for (ItemCarrinho item : itens) {
            if (item.getQuantidade() > item.getProduto().getEstoque()) {
                throw new IllegalStateException(
                    "Estoque insuficiente para '" + item.getProduto().getNome() +
                    "'. Disponível: " + item.getProduto().getEstoque()
                );
            }
        }
    }

    public void baixarEstoquePedido(List<ItemCarrinho> itens) {
        validarDisponibilidade(itens);
        for (ItemCarrinho item : itens) {
            item.getProduto().baixarEstoque(item.getQuantidade());
        }
        catalogoService.salvarAlteracoes();
    }

    public void devolverEstoquePedido(List<ItemCarrinho> itens) {
        for (ItemCarrinho item : itens) {
            item.getProduto().reporEstoque(item.getQuantidade());
        }
        catalogoService.salvarAlteracoes();
    }
}