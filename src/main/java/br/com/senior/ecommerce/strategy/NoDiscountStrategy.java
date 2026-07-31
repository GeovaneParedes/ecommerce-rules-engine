package br.com.senior.ecommerce.strategy;

import br.com.senior.ecommerce.model.DiscountApplied;
import br.com.senior.ecommerce.model.OrderRequest;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * 💡 Estratégia nula (Null Object Pattern / Default Strategy).
 *
 * Retornada quando nenhuma outra regra de desconto for elegível.
 *
 * @author Geovane Paredes
 */
@Component
public class NoDiscountStrategy implements DiscountStrategy {

    @Override
    public Optional<DiscountApplied> evaluate(OrderRequest order) {
        return Optional.empty();
    }

    @Override
    public String getStrategyName() {
        return "NO_DISCOUNT";
    }

    @Override
    public int getPriority() {
        return 999; // Menor prioridade
    }
}
