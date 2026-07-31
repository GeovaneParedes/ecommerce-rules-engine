package br.com.senior.ecommerce.model;

import java.math.BigDecimal;
import java.util.List;

/**
 * 💡 DTO de entrada representando uma solicitação de checkout no E-Commerce.
 *
 * @param customerId ID do cliente.
 * @param customerTier Nível de fidelidade (REGULAR, VIP, PLATINUM, etc).
 * @param items Lista de itens do carrinho.
 * @param couponCode Cupom promocional digitado (opcional).
 * @param shippingZipCode CEP de entrega para cálculo de frete.
 * @param isFirstPurchase Flag indicando se é a primeira compra do cliente.
 *
 * @author Geovane Paredes
 */
public record OrderRequest(
        String customerId,
        CustomerTier customerTier,
        List<CartItem> items,
        String couponCode,
        String shippingZipCode,
        boolean isFirstPurchase
) {
    public BigDecimal calculateSubtotal() {
        if (items == null || items.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return items.stream()
                .map(CartItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public int calculateTotalItemsCount() {
        if (items == null) return 0;
        return items.stream().mapToInt(CartItem::quantity).sum();
    }
}
