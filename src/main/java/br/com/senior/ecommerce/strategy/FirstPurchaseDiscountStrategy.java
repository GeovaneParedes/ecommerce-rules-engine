package br.com.senior.ecommerce.strategy;

import br.com.senior.ecommerce.model.DiscountApplied;
import br.com.senior.ecommerce.model.OrderRequest;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * 💡 Estratégia de Boas-Vindas (Primeira Compra).
 *
 * Concede um valor fixo de R$ 25,00 de desconto para novos clientes (isFirstPurchase = true) em pedidos acima de R$ 50,00.
 *
 * @author Geovane Paredes
 */
@Component
public class FirstPurchaseDiscountStrategy implements DiscountStrategy {

    @Override
    public Optional<DiscountApplied> evaluate(OrderRequest order) {
        if (!order.isFirstPurchase()) {
            return Optional.empty();
        }

        BigDecimal subtotal = order.calculateSubtotal();
        if (subtotal.compareTo(new BigDecimal("50.00")) >= 0) {
            BigDecimal discount = new BigDecimal("25.00");
            return Optional.of(new DiscountApplied(
                    "PRIMEIRA_COMPRA_R$25",
                    getStrategyName(),
                    discount,
                    "Desconto especial de boas-vindas para a primeira compra"
            ));
        }

        return Optional.empty();
    }

    @Override
    public String getStrategyName() {
        return "FIRST_PURCHASE_DISCOUNT";
    }

    @Override
    public int getPriority() {
        return 15;
    }
}
