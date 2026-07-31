package br.com.senior.ecommerce.chain;

import br.com.senior.ecommerce.chain.CheckoutRuleHandler.CheckoutContext;
import br.com.senior.ecommerce.model.CheckoutEvaluationResult;
import br.com.senior.ecommerce.model.OrderRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * 💡 Fala Dev! Pipeline Orquestrador da Cadeia de Responsabilidade (Chain of Responsibility Pattern).
 *
 * Como funciona o encadeamento?
 * 1. Passo 1 (`ValidationRuleHandler`): Valida a estrutura básica do pedido.
 * 2. Passo 2 (`DiscountRulesProcessorHandler`): Executa o Motor de Estratégias de Desconto.
 * 3. Passo 3 (`ShippingFeeCalculationHandler`): Calcula as regras de frete e isenções.
 *
 * Se qualquer passo decidir abortar a cadeia (ex: carrinho vazio), o pipeline é interrompido imediatamente.
 *
 * @author Geovane Paredes
 */
@Service
public class CheckoutPipeline {

    private static final Logger log = LoggerFactory.getLogger(CheckoutPipeline.class);

    private final ValidationRuleHandler validationHandler;
    private final DiscountRulesProcessorHandler discountHandler;
    private final ShippingFeeCalculationHandler shippingHandler;

    public CheckoutPipeline(
            ValidationRuleHandler validationHandler,
            DiscountRulesProcessorHandler discountHandler,
            ShippingFeeCalculationHandler shippingHandler
    ) {
        this.validationHandler = validationHandler;
        this.discountHandler = discountHandler;
        this.shippingHandler = shippingHandler;

        // Montagem da Cadeia de Responsabilidade: Validation -> Discounts -> Shipping
        this.validationHandler
                .setNext(this.discountHandler)
                .setNext(this.shippingHandler);
    }

    /**
     * Processa a solicitação de checkout através da cadeia de regras.
     *
     * @param order Solicitacao de checkout.
     * @return DTO consolidado com subtotal, frete, descontos e audit log.
     */
    public CheckoutEvaluationResult processCheckout(OrderRequest order) {
        log.info("Iniciando pipeline de regras para o cliente [{}]...", order.customerId());

        CheckoutContext context = new CheckoutContext(order);

        // Dispara o primeiro elo da cadeia
        validationHandler.handle(context);

        if (context.isAborted()) {
            log.warn("Pipeline de checkout abortado para o cliente [{}]: {}", order.customerId(), context.getAbortReason());
            return new CheckoutEvaluationResult(
                    order.customerId(),
                    Instant.now(),
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    List.of(),
                    context.getAuditLogs()
            );
        }

        CheckoutEvaluationResult result = new CheckoutEvaluationResult(
                order.customerId(),
                Instant.now(),
                context.getOriginalSubtotal(),
                context.getShippingFee(),
                context.calculateTotalDiscounts(),
                context.calculateFinalAmount(),
                List.copyOf(context.getAppliedDiscounts()),
                List.copyOf(context.getAuditLogs())
        );

        log.info("Pipeline concluído com sucesso. Subtotal: R$ {} | Descontos: R$ {} | Frete: R$ {} | Total Final: R$ {}",
                result.originalSubtotal(), result.totalDiscountSum(), result.shippingFee(), result.finalPayableAmount());

        return result;
    }
}
