package br.com.natalshop.repository;

import br.com.natalshop.model.CategoriaProduto;
import br.com.natalshop.model.Produto;
import br.com.natalshop.pattern.factory.CriadorProduto;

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

public class ProdutoRepository {
    private final Path caminhoArquivo;

    public ProdutoRepository(String caminhoCsv) {
        this.caminhoArquivo = Paths.get(caminhoCsv);
    }

    public List<Produto> carregarTodos() {
        List<Produto> produtos = new ArrayList<>();
        if (!Files.exists(caminhoArquivo)) {
            return produtos;
        }

        try (BufferedReader reader = Files.newBufferedReader(caminhoArquivo, StandardCharsets.UTF_8)) {
            String linha = reader.readLine();
            while ((linha = reader.readLine()) != null) {
                if (linha.isBlank()) continue;
                String[] partes = linha.split(";");
                if (partes.length < 5) continue;

                String codigo = partes[0].trim();
                String nome = partes[1].trim();
                CategoriaProduto categoria = CategoriaProduto.valueOf(partes[2].trim());
                double preco = Double.parseDouble(partes[3].trim());
                int estoque = Integer.parseInt(partes[4].trim());

                CriadorProduto criador = CriadorProduto.obterCriador(categoria);
                produtos.add(criador.criarProduto(codigo, nome, preco, estoque));
            }
        } catch (IOException e) {
            throw new RuntimeException("Erro ao ler produtos do CSV: " + e.getMessage(), e);
        }
        return produtos;
    }

    public void salvarTodos(List<Produto> produtos) {
        try {
            if (caminhoArquivo.getParent() != null) {
                Files.createDirectories(caminhoArquivo.getParent());
            }
            try (BufferedWriter writer = Files.newBufferedWriter(caminhoArquivo, StandardCharsets.UTF_8)) {
                writer.write("codigo;nome;categoria;preco;estoque");
                writer.newLine();
                for (Produto p : produtos) {
                    writer.write(String.format(Locale.US, "%s;%s;%s;%.2f;%d",
                            p.getCodigo(),
                            p.getNome().replace(";", ","),
                            p.getCategoria().name(),
                            p.getPreco(),
                            p.getEstoque()));
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Erro ao salvar produtos no CSV: " + e.getMessage(), e);
        }
    }
}