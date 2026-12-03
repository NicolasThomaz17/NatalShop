package br.com.natalshop.pattern.state;

import br.com.natalshop.model.Pedido;

public class CriadoState implements PedidoState {
    @Override public String getNomeStatus() { return "CRIADO"; }
    @Override public void avancar(Pedido pedido) { pedido.alterarEstado(new PagoState()); }
    @Override public void cancelar(Pedido pedido) { pedido.alterarEstado(new CanceladoState()); }
}