package br.com.senior.ecommerce.strategy;

import br.com.senior.ecommerce.model.DiscountApplied;
import br.com.senior.ecommerce.model.OrderRequest;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

/**
 * 💡 Estratégia de desconto por Cupom Promocional.
 *
 * Cupons Válidos:
 * - "BLACKFRIDAY20": 20% no subtotal
 * - "PROMO10": 10% no subtotal
 * - "SENIOR50": R$ 50,00 off fixo (para compras acima de R$ 100)
 *
 * @author Geovane Paredes
 */
@Component
public class CouponDiscountStrategy implements DiscountStrategy {

    @Override
    public Optional<DiscountApplied> evaluate(OrderRequest order) {
        String coupon = order.couponCode();
        if (coupon == null || coupon.trim().isEmpty()) {
            return Optional.empty();
        }

        String normalizedCoupon = coupon.trim().toUpperCase();
        BigDecimal subtotal = order.calculateSubtotal();

        return switch (normalizedCoupon) {
            case "BLACKFRIDAY20" -> {
                BigDecimal discount = subtotal.multiply(new BigDecimal("0.20")).setScale(2, RoundingMode.HALF_UP);
                yield Optional.of(new DiscountApplied("CUPOM_BLACKFRIDAY20", getStrategyName(), discount, "Cupom Black Friday 20% de desconto"));
            }
            case "PROMO10" -> {
                BigDecimal discount = subtotal.multiply(new BigDecimal("0.10")).setScale(2, RoundingMode.HALF_UP);
                yield Optional.of(new DiscountApplied("CUPOM_PROMO10", getStrategyName(), discount, "Cupom Promocional 10% de desconto"));
            }
            case "SENIOR50" -> {
                if (subtotal.compareTo(new BigDecimal("100.00")) >= 0) {
                    BigDecimal discount = new BigDecimal("50.00");
                    yield Optional.of(new DiscountApplied("CUPOM_SENIOR50", getStrategyName(), discount, "Cupom especial R$ 50,00 OFF"));
                }
                yield Optional.empty();
            }
            default -> Optional.empty();
        };
    }

    @Override
    public String getStrategyName() {
        return "COUPON_DISCOUNT";
    }

    @Override
    public int getPriority() {
        return 5; // Altíssima prioridade (cupons manuais têm destaque)
    }
}
