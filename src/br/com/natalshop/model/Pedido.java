package br.com.natalshop.model;

import br.com.natalshop.pattern.observer.PedidoObserver;
import br.com.natalshop.pattern.state.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Pedido {
    private final String id;
    private final Cliente cliente;
    private final List<ItemCarrinho> itens;
    private final String cupomAplicado;
    private final String formaPagamento;
    private final double subtotal;
    private final double desconto;
    private final double frete;
    private final double total;
    private PedidoState estado;
    private final List<PedidoObserver> observers = new ArrayList<>();

    public Pedido(String id, Cliente cliente, List<ItemCarrinho> itens, String cupomAplicado,
                  String formaPagamento, double subtotal, double desconto, double frete, double total) {
        this.id = id;
        this.cliente = cliente;
        this.itens = new ArrayList<>(itens);
        this.cupomAplicado = cupomAplicado;
        this.formaPagamento = formaPagamento;
        this.subtotal = subtotal;
        this.desconto = desconto;
        this.frete = frete;
        this.total = total;
        this.estado = new CriadoState();
    }

    public void adicionarObserver(PedidoObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void avancarStatus() {
        estado.avancar(this);
    }

    public void cancelar() {
        estado.cancelar(this);
    }

    public void alterarEstado(PedidoState novoEstado) {
        String anterior = this.estado.getNomeStatus();
        this.estado = novoEstado;
        notificarObservers(anterior, novoEstado.getNomeStatus());
    }

    public void restaurarEstado(PedidoState estadoCarregado) {
        this.estado = estadoCarregado;
    }

    private void notificarObservers(String anterior, String atual) {
        for (PedidoObserver obs : observers) {
            obs.atualizar(this, anterior, atual);
        }
    }

    public static PedidoState estadoPorNome(String nome) {
        return switch (nome.trim().toUpperCase()) {
            case "CRIADO" -> new CriadoState();
            case "PAGO" -> new PagoState();
            case "EM_PREPARACAO" -> new EmPreparacaoState();
            case "ENVIADO" -> new EnviadoState();
            case "ENTREGUE" -> new EntregueState();
            case "CANCELADO" -> new CanceladoState();
            default -> throw new IllegalArgumentException("Status de pedido desconhecido: " + nome);
        };
    }

    public String getId() { return id; }
    public Cliente getCliente() { return cliente; }
    public List<ItemCarrinho> getItens() { return Collections.unmodifiableList(itens); }
    public String getCupomAplicado() { return cupomAplicado; }
    public String getFormaPagamento() { return formaPagamento; }
    public double getSubtotal() { return subtotal; }
    public double getDesconto() { return desconto; }
    public double getFrete() { return frete; }
    public double getTotal() { return total; }
    public String getStatusAtual() { return estado.getNomeStatus(); }
}