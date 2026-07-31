package br.com.senior.ecommerce.builder;

import br.com.senior.ecommerce.model.CartItem;
import br.com.senior.ecommerce.model.CustomerTier;
import br.com.senior.ecommerce.model.OrderRequest;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 💡 Fala Dev! Fluent Builder Pattern para construção fluida de pedidos (`OrderRequest`).
 *
 * Por que usar o Builder Pattern?
 * 1. Evita o antipadrão de "Construtores Telescópicos" (ex: new OrderRequest(id, tier, items, null, "01000-000", false)).
 * 2. Garante validações em tempo de construção (ex: itens nulos ou vazios).
 * 3. Legibilidade extrema nos testes unitários e no código de aplicação.
 *
 * Exemplo de uso:
 * OrderRequest order = OrderRequestBuilder.builder()
 *      .withCustomerId("CUST-100")
 *      .withCustomerTier(CustomerTier.VIP)
 *      .addItem("PROD-1", "Notebook Pro", "ELECTRONICS", new BigDecimal("4500.00"), 1)
 *      .withCoupon("BLACKFRIDAY20")
 *      .build();
 *
 * @author Geovane Paredes
 */
public class OrderRequestBuilder {

    private String customerId = "CUST-DEFAULT";
    private CustomerTier customerTier = CustomerTier.REGULAR;
    private final List<CartItem> items = new ArrayList<>();
    private String couponCode;
    private String shippingZipCode = "01000-000";
    private boolean isFirstPurchase = false;

    private OrderRequestBuilder() {}

    public static OrderRequestBuilder builder() {
        return new OrderRequestBuilder();
    }

    public OrderRequestBuilder withCustomerId(String customerId) {
        this.customerId = customerId;
        return this;
    }

    public OrderRequestBuilder withCustomerTier(CustomerTier customerTier) {
        this.customerTier = customerTier;
        return this;
    }

    public OrderRequestBuilder addItem(CartItem item) {
        this.items.add(item);
        return this;
    }

    public OrderRequestBuilder addItem(String id, String name, String category, BigDecimal unitPrice, int quantity) {
        this.items.add(new CartItem(id, name, category, unitPrice, quantity));
        return this;
    }

    public OrderRequestBuilder withCoupon(String couponCode) {
        this.couponCode = couponCode;
        return this;
    }

    public OrderRequestBuilder withShippingZipCode(String shippingZipCode) {
        this.shippingZipCode = shippingZipCode;
        return this;
    }

    public OrderRequestBuilder isFirstPurchase(boolean isFirstPurchase) {
        this.isFirstPurchase = isFirstPurchase;
        return this;
    }

    public OrderRequest build() {
        if (items.isEmpty()) {
            throw new IllegalArgumentException("O pedido deve possuir ao menos um item no carrinho.");
        }
        return new OrderRequest(
                customerId,
                customerTier,
                List.copyOf(items),
                couponCode,
                shippingZipCode,
                isFirstPurchase
        );
    }
}
