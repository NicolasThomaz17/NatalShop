package br.com.natalshop.repository;

import br.com.natalshop.model.Cliente;
import br.com.natalshop.model.ItemCarrinho;
import br.com.natalshop.model.Pedido;
import br.com.natalshop.model.Produto;
import br.com.natalshop.pattern.observer.PedidoObserver;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public class PedidoRepository {
    private final Path caminhoArquivo;

    public PedidoRepository(String caminhoCsv) {
        this.caminhoArquivo = Paths.get(caminhoCsv);
    }

    public List<Pedido> carregarTodos(List<Produto> catalogo, PedidoObserver observerPadrao) {
        List<Pedido> pedidos = new ArrayList<>();
        if (!Files.exists(caminhoArquivo)) {
            return pedidos;
        }

        Map<String, Produto> mapaProdutos = catalogo.stream()
                .collect(Collectors.toMap(p -> p.getCodigo().toUpperCase(), p -> p, (a, b) -> a));

        try (BufferedReader reader = Files.newBufferedReader(caminhoArquivo, StandardCharsets.UTF_8)) {
            String linha = reader.readLine();
            while ((linha = reader.readLine()) != null) {
                if (linha.isBlank()) continue;
                String[] partes = linha.split(";");
                if (partes.length < 10) continue;

                String id = partes[0].trim();
                Cliente cliente = new Cliente(partes[1].trim());
                String status = partes[2].trim();
                String cupom = partes[3].trim();
                String pagamento = partes[4].trim();
                double subtotal = Double.parseDouble(partes[5].trim());
                double desconto = Double.parseDouble(partes[6].trim());
                double frete = Double.parseDouble(partes[7].trim());
                double total = Double.parseDouble(partes[8].trim());
                String itensSerializados = partes[9].trim();

                List<ItemCarrinho> itens = deserializarItens(itensSerializados, mapaProdutos);
                Pedido pedido = new Pedido(id, cliente, itens, cupom, pagamento, subtotal, desconto, frete, total);
                pedido.restaurarEstado(Pedido.estadoPorNome(status));
                if (observerPadrao != null) {
                    pedido.adicionarObserver(observerPadrao);
                }
                pedidos.add(pedido);
            }
        } catch (IOException e) {
            throw new RuntimeException("Erro ao ler pedidos do CSV: " + e.getMessage(), e);
        }
        return pedidos;
    }

    public void salvarTodos(List<Pedido> pedidos) {
        try {
            if (caminhoArquivo.getParent() != null) {
                Files.createDirectories(caminhoArquivo.getParent());
            }
            try (BufferedWriter writer = Files.newBufferedWriter(caminhoArquivo, StandardCharsets.UTF_8)) {
                writer.write("id;cliente;status;cupom;pagamento;subtotal;desconto;frete;total;itens");
                writer.newLine();
                for (Pedido p : pedidos) {
                    String itensStr = p.getItens().stream()
                            .map(i -> i.getProduto().getCodigo() + ":" + i.getQuantidade())
                            .collect(Collectors.joining("|"));

                    writer.write(String.format(Locale.US, "%s;%s;%s;%s;%s;%.2f;%.2f;%.2f;%.2f;%s",
                            p.getId(),
                            p.getCliente().getNome().replace(";", ","),
                            p.getStatusAtual(),
                            p.getCupomAplicado(),
                            p.getFormaPagamento(),
                            p.getSubtotal(),
                            p.getDesconto(),
                            p.getFrete(),
                            p.getTotal(),
                            itensStr));
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Erro ao salvar pedidos no CSV: " + e.getMessage(), e);
        }
    }

    private List<ItemCarrinho> deserializarItens(String texto, Map<String, Produto> mapaProdutos) {
        List<ItemCarrinho> itens = new ArrayList<>();
        if (texto.isBlank()) return itens;
        for (String par : texto.split("\\|")) {
            String[] dados = par.split(":");
            if (dados.length == 2) {
                Produto prod = mapaProdutos.get(dados[0].trim().toUpperCase());
                int qtd = Integer.parseInt(dados[1].trim());
                if (prod != null && qtd > 0) {
                    itens.add(new ItemCarrinho(prod, qtd));
                }
            }
        }
        return itens;
    }
}