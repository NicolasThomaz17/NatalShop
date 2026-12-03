package br.com.natalshop.model;

public enum Cupom {
    NENHUM("NENHUM", "Sem cupom aplicado"),
    NATAL10("NATAL10", "10% de desconto no valor dos produtos"),
    LUZ15("LUZ15", "15% de desconto apenas em produtos de Iluminação"),
    FRETEGRATIS("FRETEGRATIS", "Zera o valor do frete para qualquer compra");

    private final String codigo;
    private final String descricao;

    Cupom(String codigo, String descricao) {
        this.codigo = codigo;
        this.descricao = descricao;
    }

    public String getCodigo() { return codigo; }
    public String getDescricao() { return descricao; }

    public static Cupom fromCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("Informe um código de cupom válido.");
        }
        String normalizado = codigo.trim().toUpperCase();
        for (Cupom c : values()) {
            if (c != NENHUM && c.codigo.equals(normalizado)) {
                return c;
            }
        }
        throw new IllegalArgumentException("Cupom inválido ou inexistente: " + codigo);
    }
}