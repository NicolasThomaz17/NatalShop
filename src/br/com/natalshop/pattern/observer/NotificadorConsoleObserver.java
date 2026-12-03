package br.com.natalshop.pattern.observer;

import br.com.natalshop.model.Pedido;

public class NotificadorConsoleObserver implements PedidoObserver {
    @Override
    public void atualizar(Pedido pedido, String statusAnterior, String novoStatus) {
        System.out.printf("%n>>> [NOTIFICAÇÃO PARA %s] Pedido #%s: status alterado de [%s] para [%s].%n",
                pedido.getCliente().getNome().toUpperCase(),
                pedido.getId(),
                statusAnterior,
                novoStatus);
    }
}