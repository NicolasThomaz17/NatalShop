package br.com.natalshop.service;

import br.com.natalshop.model.*;
import br.com.natalshop.pattern.observer.NotificadorConsoleObserver;
import br.com.natalshop.pattern.observer.PedidoObserver;
import br.com.natalshop.pattern.strategy.DescontoStrategy;
import br.com.natalshop.repository.PedidoRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class PedidoService {
    private static final double FRETE_PADRAO = 15.00;

    private final PedidoRepository repository;
    private final EstoqueService estoqueService;
    private final PedidoObserver observerConsole;
    private final List<Pedido> pedidos;

    public PedidoService(PedidoRepository repository, CatalogoService catalogoService, EstoqueService estoqueService) {
        this.repository = repository;
        this.estoqueService = estoqueService;
        this.observerConsole = new NotificadorConsoleObserver();
        this.pedidos = new ArrayList<>(repository.carregarTodos(catalogoService.listarTodos(), observerConsole));
    }

    public double calcularFrete(double subtotal, DescontoStrategy strategy) {
        return strategy.calcularFreteFinal(subtotal, FRETE_PADRAO);
    }

    public double calcularDesconto(Carrinho carrinho, DescontoStrategy strategy) {
        return strategy.calcularDesconto(carrinho.getItens(), carrinho.calcularSubtotal());
    }

    public double calcularTotalFinal(Carrinho carrinho, DescontoStrategy strategy) {
        double subtotal = carrinho.calcularSubtotal();
        double desconto = calcularDesconto(carrinho, strategy);
        double frete = calcularFrete(subtotal, strategy);
        return Math.max(0.0, subtotal - desconto + frete);
    }

    public Pedido finalizarPedido(Cliente cliente, Carrinho carrinho, DescontoStrategy strategy, String formaPagamento) {
        if (carrinho.isVazio()) {
            throw new IllegalStateException("Não é possível finalizar o pedido com o carrinho vazio.");
        }
        if (formaPagamento == null || (!formaPagamento.equalsIgnoreCase("PIX") && !formaPagamento.equalsIgnoreCase("CARTAO"))) {
            throw new IllegalArgumentException("Forma de pagamento inválida. Escolha PIX ou CARTAO.");
        }

        estoqueService.baixarEstoquePedido(carrinho.getItens());

        double subtotal = carrinho.calcularSubtotal();
        double desconto = calcularDesconto(carrinho, strategy);
        double frete = calcularFrete(subtotal, strategy);
        double total = Math.max(0.0, subtotal - desconto + frete);

        String novoId = String.format("PED-%03d", pedidos.size() + 1);
        Pedido pedido = new Pedido(
                novoId,
                cliente,
                carrinho.getItens(),
                strategy.getCupom().getCodigo(),
                formaPagamento.toUpperCase(),
                subtotal,
                desconto,
                frete,
                total
        );
        pedido.adicionarObserver(observerConsole);

        pedidos.add(pedido);
        repository.salvarTodos(pedidos);
        carrinho.limpar();
        return pedido;
    }

    public void avancarEtapaPedido(String idPedido) {
        Pedido pedido = buscarPorId(idPedido)
                .orElseThrow(() -> new IllegalArgumentException("Pedido não encontrado: " + idPedido));
        pedido.avancarStatus();
        repository.salvarTodos(pedidos);
    }

    public void cancelarPedido(String idPedido) {
        Pedido pedido = buscarPorId(idPedido)
                .orElseThrow(() -> new IllegalArgumentException("Pedido não encontrado: " + idPedido));

        pedido.cancelar();
        estoqueService.devolverEstoquePedido(pedido.getItens());
        repository.salvarTodos(pedidos);
    }

    public Optional<Pedido> buscarPorId(String id) {
        if (id == null) return Optional.empty();
        return pedidos.stream()
                .filter(p -> p.getId().equalsIgnoreCase(id.trim()))
                .findFirst();
    }

    public List<Pedido> listarPedidos() {
        return Collections.unmodifiableList(pedidos);
    }
}