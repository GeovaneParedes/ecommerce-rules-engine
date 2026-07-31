package br.com.senior.ecommerce.strategy;

import br.com.senior.ecommerce.model.DiscountApplied;
import br.com.senior.ecommerce.model.OrderRequest;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

/**
 * 💡 Estratégia de desconto progressivo baseado no valor total do carrinho.
 *
 * Regras:
 * - Subtotal >= R$ 1.000,00 -> 15% de desconto
 * - Subtotal >= R$ 500,00  -> 10% de desconto
 * - Subtotal >= R$ 250,00  -> 5% de desconto
 *
 * @author Geovane Paredes
 */
@Component
public class ProgressiveVolumeDiscountStrategy implements DiscountStrategy {

    @Override
    public Optional<DiscountApplied> evaluate(OrderRequest order) {
        BigDecimal subtotal = order.calculateSubtotal();

        BigDecimal percentage = BigDecimal.ZERO;
        if (subtotal.compareTo(new BigDecimal("1000.00")) >= 0) {
            percentage = new BigDecimal("0.15");
        } else if (subtotal.compareTo(new BigDecimal("500.00")) >= 0) {
            percentage = new BigDecimal("0.10");
        } else if (subtotal.compareTo(new BigDecimal("250.00")) >= 0) {
            percentage = new BigDecimal("0.05");
        }

        if (percentage.compareTo(BigDecimal.ZERO) == 0) {
            return Optional.empty();
        }

        BigDecimal discountAmount = subtotal.multiply(percentage).setScale(2, RoundingMode.HALF_UP);
        int percentInt = percentage.multiply(new BigDecimal("100")).intValue();

        String ruleName = String.format("PROGRESSIVO_%d%%", percentInt);
        String description = String.format("Desconto progressivo de %d%% para compras acima de R$ %s",
                percentInt, (percentInt == 15 ? "1.000,00" : percentInt == 10 ? "500,00" : "250,00"));

        return Optional.of(new DiscountApplied(ruleName, getStrategyName(), discountAmount, description));
    }

    @Override
    public String getStrategyName() {
        return "PROGRESSIVE_VOLUME_DISCOUNT";
    }

    @Override
    public int getPriority() {
        return 20;
    }
}
