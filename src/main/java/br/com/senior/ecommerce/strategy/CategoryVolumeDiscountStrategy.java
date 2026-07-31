package br.com.senior.ecommerce.strategy;

import br.com.senior.ecommerce.model.CartItem;
import br.com.senior.ecommerce.model.DiscountApplied;
import br.com.senior.ecommerce.model.OrderRequest;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

/**
 * 💡 Estratégia de Desconto por Categoria e Volume.
 *
 * Regra: Se o cliente comprar 3 ou mais itens da categoria "ELECTRONICS",
 * ganha 10% de desconto sobre o valor total dos eletrônicos.
 *
 * @author Geovane Paredes
 */
@Component
public class CategoryVolumeDiscountStrategy implements DiscountStrategy {

    private static final String TARGET_CATEGORY = "ELECTRONICS";
    private static final int MIN_QUANTITY = 3;

    @Override
    public Optional<DiscountApplied> evaluate(OrderRequest order) {
        if (order.items() == null) {
            return Optional.empty();
        }

        int electronicsCount = order.items().stream()
                .filter(item -> TARGET_CATEGORY.equalsIgnoreCase(item.category()))
                .mapToInt(CartItem::quantity)
                .sum();

        if (electronicsCount >= MIN_QUANTITY) {
            BigDecimal electronicsSubtotal = order.items().stream()
                    .filter(item -> TARGET_CATEGORY.equalsIgnoreCase(item.category()))
                    .map(CartItem::getTotalPrice)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal discount = electronicsSubtotal.multiply(new BigDecimal("0.10")).setScale(2, RoundingMode.HALF_UP);

            return Optional.of(new DiscountApplied(
                    "CATEGORIA_ELETRONICOS_10%",
                    getStrategyName(),
                    discount,
                    "Desconto de 10% em eletrônicos para compras de 3 ou mais unidades"
            ));
        }

        return Optional.empty();
    }

    @Override
    public String getStrategyName() {
        return "CATEGORY_VOLUME_DISCOUNT";
    }

    @Override
    public int getPriority() {
        return 25;
    }
}
