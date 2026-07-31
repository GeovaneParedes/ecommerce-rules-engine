package br.com.senior.ecommerce.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * 💡 DTO de saída consolidado do cálculo de checkout.
 *
 * Contém detalhamento completo de subtotal, frete, descontos agrupados e valor final a pagar,
 * além do log de auditoria do encadeamento de regras.
 *
 * @param customerId ID do cliente.
 * @param timestamp Data/hora ISO da avaliação.
 * @param originalSubtotal Valor bruto original dos itens.
 * @param shippingFee Valor final do frete.
 * @param totalDiscountSum Soma total de todos os descontos aplicados.
 * @param finalPayableAmount Valor total líquido final a ser cobrado no gateway de pagamento.
 * @param appliedDiscounts Lista detalhada dos descontos concedidos.
 * @param executionAuditLog Log de auditoria da execução das regras.
 *
 * @author Geovane Paredes
 */
public record CheckoutEvaluationResult(
        String customerId,
        Instant timestamp,
        BigDecimal originalSubtotal,
        BigDecimal shippingFee,
        BigDecimal totalDiscountSum,
        BigDecimal finalPayableAmount,
        List<DiscountApplied> appliedDiscounts,
        List<String> executionAuditLog
) {}
