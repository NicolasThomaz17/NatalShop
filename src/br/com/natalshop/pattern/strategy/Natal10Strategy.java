package br.com.natalshop.pattern.strategy;

import br.com.natalshop.model.Cupom;
import br.com.natalshop.model.ItemCarrinho;

import java.util.List;

public class Natal10Strategy implements DescontoStrategy {
    @Override public Cupom getCupom() { return Cupom.NATAL10; }
    @Override public double calcularDesconto(List<ItemCarrinho> itens, double subtotal) {
        return subtotal * 0.10;
    }
    @Override public double calcularFreteFinal(double subtotal, double freteBase) {
        return subtotal > 200.0 ? 0.0 : freteBase;
    }
}