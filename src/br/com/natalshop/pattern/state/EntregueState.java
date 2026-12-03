package br.com.natalshop.pattern.state;

import br.com.natalshop.model.Pedido;

public class EntregueState implements PedidoState {
    @Override public String getNomeStatus() { return "ENTREGUE"; }
    @Override public void avancar(Pedido pedido) {
        throw new IllegalStateException("O pedido já foi ENTREGUE ao destinatário.");
    }
    @Override public void cancelar(Pedido pedido) {
        throw new IllegalStateException("Cancelamento não permitido: o pedido já foi ENTREGUE.");
    }
}