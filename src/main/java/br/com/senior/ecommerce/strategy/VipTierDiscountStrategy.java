package br.com.senior.ecommerce.strategy;

import br.com.senior.ecommerce.model.CustomerTier;
import br.com.senior.ecommerce.model.DiscountApplied;
import br.com.senior.ecommerce.model.OrderRequest;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

/**
 * 💡 Estratégia de desconto baseada no Nível de Fidelidade (CustomerTier).
 *
 * Descontos:
 * - PLATINUM: 20%
 * - VIP: 15%
 * - GOLD: 10%
 * - SILVER: 5%
 *
 * @author Geovane Paredes
 */
@Component
public class VipTierDiscountStrategy implements DiscountStrategy {

    @Override
    public Optional<DiscountApplied> evaluate(OrderRequest order) {
        CustomerTier tier = order.customerTier();
        if (tier == null || tier == CustomerTier.REGULAR) {
            return Optional.empty();
        }

        BigDecimal percentage = switch (tier) {
            case PLATINUM -> new BigDecimal("0.20");
            case VIP -> new BigDecimal("0.15");
            case GOLD -> new BigDecimal("0.10");
            case SILVER -> new BigDecimal("0.05");
            default -> BigDecimal.ZERO;
        };

        if (percentage.compareTo(BigDecimal.ZERO) == 0) {
            return Optional.empty();
        }

        BigDecimal subtotal = order.calculateSubtotal();
        BigDecimal discountAmount = subtotal.multiply(percentage).setScale(2, RoundingMode.HALF_UP);

        String ruleName = String.format("FIDELIDADE_%s_%d%%", tier.name(), percentage.multiply(new BigDecimal("100")).intValue());
        String description = String.format("Desconto exclusivo de %d%% para cliente nível %s",
                percentage.multiply(new BigDecimal("100")).intValue(), tier.name());

        return Optional.of(new DiscountApplied(ruleName, getStrategyName(), discountAmount, description));
    }

    @Override
    public String getStrategyName() {
        return "VIP_TIER_DISCOUNT";
    }

    @Override
    public int getPriority() {
        return 10; // Alta prioridade
    }
}
