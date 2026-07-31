package br.com.senior.ecommerce.chain;

import br.com.senior.ecommerce.model.OrderRequest;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * 💡 Passo 3 do Chain of Responsibility: Cálculo Dinâmico de Frete.
 *
 * Regras:
 * - Frete Grátis se subtotal original >= R$ 300,00 ou cupom == "FRETEGRATIS".
 * - Caso contrário, taxa base de frete R$ 15,00 + R$ 2,00 por item no carrinho.
 *
 * @author Geovane Paredes
 */
@Component
public class ShippingFeeCalculationHandler extends CheckoutRuleHandler {

    @Override
    public void handle(CheckoutContext context) {
        if (context.isAborted()) return;

        OrderRequest order = context.getOrderRequest();
        BigDecimal subtotal = context.getOriginalSubtotal();

        boolean isFreeShippingCoupon = "FRETEGRATIS".equalsIgnoreCase(order.couponCode());
        boolean isFreeShippingSubtotalThreshold = subtotal.compareTo(new BigDecimal("300.00")) >= 0;

        if (isFreeShippingCoupon || isFreeShippingSubtotalThreshold) {
            context.setShippingFee(BigDecimal.ZERO);
            String reason = isFreeShippingCoupon ? "Cupom FRETEGRATIS ativado" : "Subtotal >= R$ 300,00";
            context.addAuditLog("Passo 3/3: Frete Grátis concedido (" + reason + ").");
        } else {
            int itemCount = order.calculateTotalItemsCount();
            BigDecimal baseFee = new BigDecimal("15.00");
            BigDecimal perItemFee = new BigDecimal("2.00").multiply(BigDecimal.valueOf(itemCount));
            BigDecimal totalShipping = baseFee.add(perItemFee);

            context.setShippingFee(totalShipping);
            context.addAuditLog(String.format("Passo 3/3: Cálculo de Frete -> R$ %s (Taxa base R$ 15,00 + %d itens)",
                    totalShipping, itemCount));
        }

        doNext(context);
    }
}
