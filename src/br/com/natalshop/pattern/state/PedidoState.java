package br.com.natalshop.pattern.state;

import br.com.natalshop.model.Pedido;

public interface PedidoState {
    String getNomeStatus();
    void avancar(Pedido pedido);
    void cancelar(Pedido pedido);
}