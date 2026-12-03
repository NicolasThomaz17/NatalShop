package br.com.natalshop.pattern.state;

import br.com.natalshop.model.Pedido;

public class EnviadoState implements PedidoState {
    @Override public String getNomeStatus() { return "ENVIADO"; }
    @Override public void avancar(Pedido pedido) { pedido.alterarEstado(new EntregueState()); }
    @Override public void cancelar(Pedido pedido) {
        throw new IllegalStateException("Cancelamento bloqueado: o pedido já foi ENVIADO para transporte.");
    }
}