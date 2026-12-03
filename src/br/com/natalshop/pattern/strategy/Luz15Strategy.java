package br.com.natalshop.pattern.strategy;

import br.com.natalshop.model.CategoriaProduto;
import br.com.natalshop.model.Cupom;
import br.com.natalshop.model.ItemCarrinho;

import java.util.List;

public class Luz15Strategy implements DescontoStrategy {
    @Override public Cupom getCupom() { return Cupom.LUZ15; }
    @Override public double calcularDesconto(List<ItemCarrinho> itens, double subtotal) {
        return itens.stream()
                .filter(i -> i.getProduto().getCategoria() == CategoriaProduto.ILUMINACAO)
                .mapToDouble(i -> i.getSubtotal() * 0.15)
                .sum();
    }
    @Override public double calcularFreteFinal(double subtotal, double freteBase) {
        return subtotal > 200.0 ? 0.0 : freteBase;
    }
}