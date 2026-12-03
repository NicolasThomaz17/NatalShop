package br.com.natalshop.model;

public enum CategoriaProduto {
    ARVORES_NATAL("Árvores de Natal"),
    ILUMINACAO("Iluminação"),
    ENFEITES("Enfeites"),
    ACESSORIOS("Acessórios");

    private final String descricao;

    CategoriaProduto(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    public static CategoriaProduto fromOpcao(int opcao) {
        return switch (opcao) {
            case 1 -> ARVORES_NATAL;
            case 2 -> ILUMINACAO;
            case 3 -> ENFEITES;
            case 4 -> ACESSORIOS;
            default -> throw new IllegalArgumentException("Categoria inválida.");
        };
    }
}