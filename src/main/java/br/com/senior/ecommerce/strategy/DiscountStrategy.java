package br.com.senior.ecommerce.strategy;

import br.com.senior.ecommerce.model.DiscountApplied;
import br.com.senior.ecommerce.model.OrderRequest;

import java.util.Optional;

/**
 * 💡 Fala Dev! Interface do Strategy Pattern para cálculo de descontos.
 *
 * Princípio SOLID (Open/Closed Principle):
 * O sistema pode receber N novas regras de negócio ou campanhas de marketing
 * SEM precisar alterar nenhuma linha de código dos controladores ou de estratégias existentes.
 * Basta criar uma nova classe que implemente `DiscountStrategy` e anotá-la com `@Component`.
 *
 * @author Geovane Paredes
 */
public interface DiscountStrategy {

    /**
     * Avalia se a regra se aplica ao pedido e calcula o desconto.
     *
     * @param order Contexto do pedido.
     * @return Optional contendo o desconto aplicado se for elegível, ou Optional.empty().
     */
    Optional<DiscountApplied> evaluate(OrderRequest order);

    /**
     * Nome amigável da estratégia.
     */
    String getStrategyName();

    /**
     * Prioridade de execução da estratégia (menor número = maior prioridade).
     */
    default int getPriority() {
        return 100;
    }
}
