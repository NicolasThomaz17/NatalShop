package br.com.natalshop.pattern.strategy;

import br.com.natalshop.model.Cupom;
import br.com.natalshop.model.ItemCarrinho;

import java.util.List;

public class FreteGratisStrategy implements DescontoStrategy {
    @Override public Cupom getCupom() { return Cupom.FRETEGRATIS; }
    @Override public double calcularDesconto(List<ItemCarrinho> itens, double subtotal) { return 0.0; }
    @Override public double calcularFreteFinal(double subtotal, double freteBase) { return 0.0; }
}