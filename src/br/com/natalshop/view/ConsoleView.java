package br.com.natalshop.view;

import br.com.natalshop.controller.LojaController;
import br.com.natalshop.model.*;

import java.util.List;
import java.util.Scanner;

public class ConsoleView {
    private final LojaController controller;
    private final Scanner scanner;

    public ConsoleView(LojaController controller) {
        this.controller = controller;
        this.scanner = new Scanner(System.in);
    }

    public void iniciar() {
        exibirCabecalho();
        boolean executando = true;

        while (executando) {
            exibirMenuPrincipal();
            String opcao = scanner.nextLine().trim();

            try {
                switch (opcao) {
                    case "1" -> consultarCatalogoPorCategoria();
                    case "2" -> listarTodosProdutos();
                    case "3" -> cadastrarProduto();
                    case "4" -> gerenciarCarrinho();
                    case "5" -> visualizarCarrinhoETotais();
                    case "6" -> aplicarCupomDesconto();
                    case "7" -> finalizarPedido();
                    case "8" -> consultarPedidos();
                    case "9" -> avancarEtapaPedido();
                    case "10" -> cancelarPedido();
                    case "0" -> {
                        executando = false;
                        System.out.println("\nObrigado por utilizar o NatalShop! Até logo.");
                    }
                    default -> System.out.println("\n[ERRO] Opção inválida. Tente novamente.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("\n[AVISO] " + e.getMessage());
            } catch (Exception e) {
                System.out.println("\n[ERRO INESPERADO] " + e.getMessage());
            }
        }
    }

    private void exibirCabecalho() {
        System.out.println("=======================================================");
        System.out.println("        NATALSHOP - E-COMMERCE NATALINO EM JAVA        ");
        System.out.println("        Usuário ativo: " + controller.getClienteAtual().getNome());
        System.out.println("=======================================================");
    }

    private void exibirMenuPrincipal() {
        System.out.println("\n-------------------- MENU PRINCIPAL --------------------");
        System.out.println("1. Consultar catálogo por categoria");
        System.out.println("2. Listar todos os produtos");
        System.out.println("3. Cadastrar novo produto (Factory Method)");
        System.out.println("4. Adicionar / Alterar / Remover item no carrinho");
        System.out.println("5. Visualizar carrinho e resumo de valores");
        System.out.println("6. Aplicar cupom de desconto (Strategy)");
        System.out.println("7. Finalizar pedido (Checkout)");
        System.out.println("8. Consultar meus pedidos e status");
        System.out.println("9. Simular avanço de etapa do pedido (State + Observer)");
        System.out.println("10. Cancelar pedido (State + Observer)");
        System.out.println("0. Sair");
        System.out.print("Escolha uma opção: ");
    }

    private void consultarCatalogoPorCategoria() {
        System.out.println("\n--- CATEGORIAS DISPONÍVEIS ---");
        System.out.println("1. Árvores de Natal");
        System.out.println("2. Iluminação");
        System.out.println("3. Enfeites");
        System.out.println("4. Acessórios");
        System.out.print("Escolha a categoria: ");

        int escolha = lerInteiro();
        CategoriaProduto categoria = CategoriaProduto.fromOpcao(escolha);
        List<Produto> produtos = controller.listarProdutosPorCategoria(categoria);

        System.out.println("\n=== CATÁLOGO: " + categoria.getDescricao().toUpperCase() + " ===");
        exibirTabelaProdutos(produtos);
    }

    private void listarTodosProdutos() {
        System.out.println("\n=== CATÁLOGO COMPLETO NATALSHOP ===");
        exibirTabelaProdutos(controller.listarTodosProdutos());
    }

    private void exibirTabelaProdutos(List<Produto> produtos) {
        if (produtos.isEmpty()) {
            System.out.println("Nenhum produto encontrado.");
            return;
        }
        System.out.printf("%-8s | %-36s | %-18s | %-10s | %-7s%n",
                "CÓDIGO", "NOME", "CATEGORIA", "PREÇO", "ESTOQUE");
        System.out.println("-------------------------------------------------------------------------------------------");
        for (Produto p : produtos) {
            System.out.printf("%-8s | %-36s | %-18s | R$ %7.2f | %4d un%n",
                    p.getCodigo(),
                    p.getNome(),
                    p.getCategoria().getDescricao(),
                    p.getPreco(),
                    p.getEstoque());
        }
    }

    private void cadastrarProduto() {
        System.out.println("\n--- CADASTRO DE NOVO PRODUTO ---");
        System.out.println("Categoria: 1-Árvores | 2-Iluminação | 3-Enfeites | 4-Acessórios");
        System.out.print("Escolha a categoria: ");
        CategoriaProduto categoria = CategoriaProduto.fromOpcao(lerInteiro());

        System.out.print("Código do produto (ex: ARV03): ");
        String codigo = scanner.nextLine().trim();

        System.out.print("Nome do produto: ");
        String nome = scanner.nextLine().trim();

        System.out.print("Preço (ex: 99.90): ");
        double preco = lerDouble();

        System.out.print("Quantidade em estoque: ");
        int estoque = lerInteiro();

        Produto criado = controller.cadastrarNovoProduto(codigo, nome, categoria, preco, estoque);
        System.out.printf("[SUCESSO] Produto '%s' (%s) cadastrado na categoria %s!%n",
                criado.getNome(), criado.getCodigo(), criado.getCategoria().getDescricao());
    }

    private void gerenciarCarrinho() {
        System.out.println("\n--- GERENCIAR CARRINHO ---");
        System.out.println("1. Adicionar produto ou alterar quantidade");
        System.out.println("2. Remover produto do carrinho");
        System.out.print("Escolha: ");
        String subOpcao = scanner.nextLine().trim();

        if ("1".equals(subOpcao)) {
            System.out.print("Informe o código do produto: ");
            String codigo = scanner.nextLine().trim();
            System.out.print("Informe a quantidade desejada: ");
            int qtd = lerInteiro();
            controller.adicionarOuAtualizarItemCarrinho(codigo, qtd);
            System.out.println("[SUCESSO] Carrinho atualizado!");
        } else if ("2".equals(subOpcao)) {
            System.out.print("Informe o código do produto para remover: ");
            String codigo = scanner.nextLine().trim();
            controller.removerItemCarrinho(codigo);
            System.out.println("[SUCESSO] Item removido do carrinho.");
        } else {
            System.out.println("[AVISO] Subopção inválida.");
        }
    }

    private void visualizarCarrinhoETotais() {
        Carrinho carrinho = controller.getCarrinho();
        System.out.println("\n=== SEU CARRINHO DE COMPRAS ===");
        if (carrinho.isVazio()) {
            System.out.println("O carrinho está vazio.");
            return;
        }

        System.out.printf("%-8s | %-34s | %-5s | %-10s | %-10s%n",
                "CÓDIGO", "PRODUTO", "QTD", "UNITÁRIO", "SUBTOTAL");
        System.out.println("--------------------------------------------------------------------------------");
        for (ItemCarrinho item : carrinho.getItens()) {
            System.out.printf("%-8s | %-34s | %-5d | R$ %7.2f | R$ %7.2f%n",
                    item.getProduto().getCodigo(),
                    item.getProduto().getNome(),
                    item.getQuantidade(),
                    item.getProduto().getPreco(),
                    item.getSubtotal());
        }
        System.out.println("--------------------------------------------------------------------------------");
        System.out.printf("Cupom ativo   : %s (%s)%n",
                controller.getCupomAtual().getCodigo(), controller.getCupomAtual().getDescricao());
        System.out.printf("Subtotal      : R$ %.2f%n", controller.getSubtotalCarrinho());
        System.out.printf("Desconto      : - R$ %.2f%n", controller.getDescontoCarrinho());
        System.out.printf("Frete         : R$ %.2f (Grátis acima de R$ 200,00)%n", controller.getFreteCarrinho());
        System.out.printf("TOTAL A PAGAR : R$ %.2f%n", controller.getTotalCarrinho());
    }

    private void aplicarCupomDesconto() {
        System.out.println("\n--- CUPONS DISPONÍVEIS ---");
        System.out.println("* NATAL10     -> 10% de desconto no pedido");
        System.out.println("* LUZ15       -> 15% de desconto apenas sobre itens de Iluminação");
        System.out.println("* FRETEGRATIS -> Frete grátis para qualquer valor");
        System.out.print("Digite o código do cupom: ");
        String codigo = scanner.nextLine().trim();

        controller.aplicarCupom(codigo);
        System.out.println("[SUCESSO] Cupom " + controller.getCupomAtual().getCodigo() + " aplicado!");
        visualizarCarrinhoETotais();
    }

    private void finalizarPedido() {
        if (controller.getCarrinho().isVazio()) {
            System.out.println("\n[AVISO] Seu carrinho está vazio. Adicione produtos antes de finalizar.");
            return;
        }

        visualizarCarrinhoETotais();
        System.out.println("\n--- PAGAMENTO SIMULADO ---");
        System.out.println("1. PIX");
        System.out.println("2. CARTAO");
        System.out.print("Escolha a forma de pagamento: ");
        String op = scanner.nextLine().trim();

        String formaPagamento = switch (op) {
            case "1", "PIX", "pix" -> "PIX";
            case "2", "CARTAO", "cartao" -> "CARTAO";
            default -> throw new IllegalArgumentException("Opção de pagamento inválida.");
        };

        System.out.print("Confirmar fechamento do pedido? (S/N): ");
        String confirmacao = scanner.nextLine().trim();
        if (!confirmacao.equalsIgnoreCase("S")) {
            System.out.println("Finalização cancelada pelo usuário.");
            return;
        }

        Pedido pedido = controller.finalizarCompra(formaPagamento);
        System.out.printf("%n[SUCESSO] Pedido #%s gerado com status [%s]! Total: R$ %.2f (%s)%n",
                pedido.getId(), pedido.getStatusAtual(), pedido.getTotal(), pedido.getFormaPagamento());
    }

    private void consultarPedidos() {
        List<Pedido> pedidos = controller.listarPedidos();
        System.out.println("\n=== HISTÓRICO DE PEDIDOS ===");
        if (pedidos.isEmpty()) {
            System.out.println("Nenhum pedido realizado até o momento.");
            return;
        }

        for (Pedido p : pedidos) {
            System.out.printf("Pedido #%-8s | Status: %-14s | Pagamento: %-6s | Cupom: %-11s | Total: R$ %.2f%n",
                    p.getId(), p.getStatusAtual(), p.getFormaPagamento(), p.getCupomAplicado(), p.getTotal());
            for (ItemCarrinho item : p.getItens()) {
                System.out.printf("   - %dx %s (%s) -> R$ %.2f%n",
                        item.getQuantidade(),
                        item.getProduto().getNome(),
                        item.getProduto().getCodigo(),
                        item.getSubtotal());
            }
        }
    }

    private void avancarEtapaPedido() {
        consultarPedidos();
        if (controller.listarPedidos().isEmpty()) return;

        System.out.print("\nInforme o ID do pedido para avançar o status (ex: PED-001): ");
        String id = scanner.nextLine().trim();
        controller.avancarEtapaPedido(id);
    }

    private void cancelarPedido() {
        consultarPedidos();
        if (controller.listarPedidos().isEmpty()) return;

        System.out.print("\nInforme o ID do pedido para cancelar (ex: PED-001): ");
        String id = scanner.nextLine().trim();
        controller.cancelarPedido(id);
        System.out.println("[SUCESSO] Pedido cancelado e itens devolvidos ao estoque.");
    }

    private int lerInteiro() {
        String entrada = scanner.nextLine().trim();
        try {
            return Integer.parseInt(entrada);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Valor numérico inteiro inválido: '" + entrada + "'");
        }
    }

    private double lerDouble() {
        String entrada = scanner.nextLine().trim().replace(",", ".");
        try {
            return Double.parseDouble(entrada);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Valor decimal inválido: '" + entrada + "'");
        }
    }
}