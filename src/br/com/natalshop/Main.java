package br.com.natalshop;

import br.com.natalshop.controller.LojaController;
import br.com.natalshop.repository.PedidoRepository;
import br.com.natalshop.repository.ProdutoRepository;
import br.com.natalshop.service.CatalogoService;
import br.com.natalshop.service.EstoqueService;
import br.com.natalshop.service.PedidoService;
import br.com.natalshop.view.ConsoleView;

public class Main {
    public static void main(String[] args) {
        ProdutoRepository produtoRepository = new ProdutoRepository("data/produtos.csv");
        PedidoRepository pedidoRepository = new PedidoRepository("data/pedidos.csv");

        CatalogoService catalogoService = new CatalogoService(produtoRepository);
        EstoqueService estoqueService = new EstoqueService(catalogoService);
        PedidoService pedidoService = new PedidoService(pedidoRepository, catalogoService, estoqueService);

        LojaController controller = new LojaController(catalogoService, pedidoService);
        ConsoleView view = new ConsoleView(controller);

        view.iniciar();
    }
}