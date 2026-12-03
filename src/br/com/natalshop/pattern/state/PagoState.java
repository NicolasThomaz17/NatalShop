package br.com.natalshop.pattern.state;

import br.com.natalshop.model.Pedido;

public class PagoState implements PedidoState {
    @Override public String getNomeStatus() { return "PAGO"; }
    @Override public void avancar(Pedido pedido) { pedido.alterarEstado(new EmPreparacaoState()); }
    @Override public void cancelar(Pedido pedido) { pedido.alterarEstado(new CanceladoState()); }
}