package br.com.natalshop.controller;

import br.com.natalshop.model.*;
import br.com.natalshop.pattern.strategy.DescontoStrategy;
import br.com.natalshop.service.CatalogoService;
import br.com.natalshop.service.PedidoService;

import java.util.List;

public class LojaController {
    private final Cliente clienteAtual;
    private final Carrinho carrinho;
    private final CatalogoService catalogoService;
    private final PedidoService pedidoService;
    private DescontoStrategy estrategiaDescontoAtual;
    private boolean cupomAplicadoNoCarrinho;

    public LojaController(CatalogoService catalogoService, PedidoService pedidoService) {
        this.clienteAtual = new Cliente("Cliente NatalShop");
        this.carrinho = new Carrinho();
        this.catalogoService = catalogoService;
        this.pedidoService = pedidoService;
        this.estrategiaDescontoAtual = DescontoStrategy.paraCupom(Cupom.NENHUM);
        this.cupomAplicadoNoCarrinho = false;
    }

    public Cliente getClienteAtual() {
        return clienteAtual;
    }

    public List<Produto> listarTodosProdutos() {
        return catalogoService.listarTodos();
    }

    public List<Produto> listarProdutosPorCategoria(CategoriaProduto categoria) {
        return catalogoService.listarPorCategoria(categoria);
    }

    public Produto cadastrarNovoProduto(String codigo, String nome, CategoriaProduto categoria, double preco, int estoque) {
        return catalogoService.cadastrarProduto(codigo, nome, categoria, preco, estoque);
    }

    public void adicionarOuAtualizarItemCarrinho(String codigoProduto, int quantidade) {
        Produto produto = catalogoService.buscarPorCodigo(codigoProduto)
                .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado com o código: " + codigoProduto));
        carrinho.adicionarOuAtualizar(produto, quantidade);
    }

    public void removerItemCarrinho(String codigoProduto) {
        carrinho.remover(codigoProduto);
        if (carrinho.isVazio()) {
            resetarCupom();
        }
    }

    public void aplicarCupom(String codigoCupom) {
        if (carrinho.isVazio()) {
            throw new IllegalStateException("Adicione itens ao carrinho antes de aplicar um cupom.");
        }
        if (cupomAplicadoNoCarrinho) {
            throw new IllegalStateException("Um cupom já foi aplicado a este carrinho (" + estrategiaDescontoAtual.getCupom().getCodigo() + ").");
        }
        Cupom cupom = Cupom.fromCodigo(codigoCupom);
        this.estrategiaDescontoAtual = DescontoStrategy.paraCupom(cupom);
        this.cupomAplicadoNoCarrinho = true;
    }

    public Pedido finalizarCompra(String formaPagamento) {
        Pedido pedido = pedidoService.finalizarPedido(clienteAtual, carrinho, estrategiaDescontoAtual, formaPagamento);
        resetarCupom();
        return pedido;
    }

    public List<Pedido> listarPedidos() {
        return pedidoService.listarPedidos();
    }

    public void avancarEtapaPedido(String idPedido) {
        pedidoService.avancarEtapaPedido(idPedido);
    }

    public void cancelarPedido(String idPedido) {
        pedidoService.cancelarPedido(idPedido);
    }

    public Carrinho getCarrinho() {
        return carrinho;
    }

    public Cupom getCupomAtual() {
        return estrategiaDescontoAtual.getCupom();
    }

    public double getSubtotalCarrinho() {
        return carrinho.calcularSubtotal();
    }

    public double getDescontoCarrinho() {
        return carrinho.isVazio() ? 0.0 : pedidoService.calcularDesconto(carrinho, estrategiaDescontoAtual);
    }

    public double getFreteCarrinho() {
        return carrinho.isVazio() ? 0.0 : pedidoService.calcularFrete(carrinho.calcularSubtotal(), estrategiaDescontoAtual);
    }

    public double getTotalCarrinho() {
        return carrinho.isVazio() ? 0.0 : pedidoService.calcularTotalFinal(carrinho, estrategiaDescontoAtual);
    }

    private void resetarCupom() {
        this.estrategiaDescontoAtual = DescontoStrategy.paraCupom(Cupom.NENHUM);
        this.cupomAplicadoNoCarrinho = false;
    }
}