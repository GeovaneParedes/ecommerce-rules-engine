package br.com.senior.ecommerce.model;

import java.math.BigDecimal;

/**
 * 💡 Registro individual de desconto concedido durante a avaliação do pedido.
 *
 * @param ruleName Nome da regra aplicada (ex: VIP_TIER_15%, COUPON_PROMO10).
 * @param strategyType Tipo de estratégia utilizada (STRATEGY_VIP, STRATEGY_COUPON, etc).
 * @param amount Valor absoluto concedido em R$.
 * @param description Justificativa explicativa.
 *
 * @author Geovane Paredes
 */
public record DiscountApplied(
        String ruleName,
        String strategyType,
        BigDecimal amount,
        String description
) {}
