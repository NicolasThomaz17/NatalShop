package br.com.natalshop.pattern.state;

import br.com.natalshop.model.Pedido;

public class EmPreparacaoState implements PedidoState {
    @Override public String getNomeStatus() { return "EM_PREPARACAO"; }
    @Override public void avancar(Pedido pedido) { pedido.alterarEstado(new EnviadoState()); }
    @Override public void cancelar(Pedido pedido) {
        throw new IllegalStateException("Cancelamento não permitido: o pedido já está EM_PREPARACAO.");
    }
}