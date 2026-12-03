package br.com.natalshop.pattern.state;

import br.com.natalshop.model.Pedido;

public class CanceladoState implements PedidoState {
    @Override public String getNomeStatus() { return "CANCELADO"; }
    @Override public void avancar(Pedido pedido) {
        throw new IllegalStateException("Operação inválida: um pedido CANCELADO não pode avançar.");
    }
    @Override public void cancelar(Pedido pedido) {
        throw new IllegalStateException("O pedido já encontra-se CANCELADO.");
    }
}