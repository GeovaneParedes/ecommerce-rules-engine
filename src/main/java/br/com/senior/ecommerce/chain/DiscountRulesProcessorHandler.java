package br.com.senior.ecommerce.chain;

import br.com.senior.ecommerce.model.DiscountApplied;
import br.com.senior.ecommerce.model.OrderRequest;
import br.com.senior.ecommerce.strategy.DiscountStrategy;
import br.com.senior.ecommerce.strategy.DiscountStrategyFactory;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * 💡 Passo 2 do Chain of Responsibility: Execução do Motor de Descontos (Strategy Integration).
 *
 * Avalia todas as estratégias de desconto disponíveis no sistema e aplica os descontos elegíveis.
 *
 * @author Geovane Paredes
 */
@Component
public class DiscountRulesProcessorHandler extends CheckoutRuleHandler {

    private final DiscountStrategyFactory strategyFactory;

    public DiscountRulesProcessorHandler(DiscountStrategyFactory strategyFactory) {
        this.strategyFactory = strategyFactory;
    }

    @Override
    public void handle(CheckoutContext context) {
        if (context.isAborted()) return;

        OrderRequest order = context.getOrderRequest();
        List<DiscountStrategy> strategies = strategyFactory.getAllOrderedStrategies();

        int appliedCount = 0;
        for (DiscountStrategy strategy : strategies) {
            Optional<DiscountApplied> result = strategy.evaluate(order);
            if (result.isPresent()) {
                DiscountApplied discount = result.get();
                context.addDiscount(discount);
                context.addAuditLog(String.format("Desconto Aplicado -> [%s]: R$ %s (%s)",
                        discount.ruleName(), discount.amount(), discount.description()));
                appliedCount++;
            }
        }

        if (appliedCount == 0) {
            context.addAuditLog("Passo 2/3: Nenhuma regra de desconto foi elegível para este pedido.");
        } else {
            context.addAuditLog(String.format("Passo 2/3: Aplicados %d desconto(s) no total de R$ %s.",
                    appliedCount, context.calculateTotalDiscounts()));
        }

        doNext(context);
    }
}
