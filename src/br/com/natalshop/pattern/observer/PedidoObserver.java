package br.com.natalshop.pattern.observer;

import br.com.natalshop.model.Pedido;

public interface PedidoObserver {
    void atualizar(Pedido pedido, String statusAnterior, String novoStatus);
}