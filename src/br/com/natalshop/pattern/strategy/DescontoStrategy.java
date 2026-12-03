package br.com.natalshop.pattern.strategy;

import br.com.natalshop.model.Cupom;
import br.com.natalshop.model.ItemCarrinho;
import java.util.List;

public interface DescontoStrategy {
    Cupom getCupom();
    double calcularDesconto(List<ItemCarrinho> itens, double subtotal);
    double calcularFreteFinal(double subtotal, double freteBase);

    static DescontoStrategy paraCupom(Cupom cupom) {
        return switch (cupom) {
            case NENHUM -> new SemDescontoStrategy();
            case NATAL10 -> new Natal10Strategy();
            case LUZ15 -> new Luz15Strategy();
            case FRETEGRATIS -> new FreteGratisStrategy();
        };
    }
}