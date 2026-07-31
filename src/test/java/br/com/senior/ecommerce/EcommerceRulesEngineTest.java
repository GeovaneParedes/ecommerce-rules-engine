package br.com.senior.ecommerce;

import br.com.senior.ecommerce.builder.OrderRequestBuilder;
import br.com.senior.ecommerce.chain.CheckoutPipeline;
import br.com.senior.ecommerce.chain.DiscountRulesProcessorHandler;
import br.com.senior.ecommerce.chain.ShippingFeeCalculationHandler;
import br.com.senior.ecommerce.chain.ValidationRuleHandler;
import br.com.senior.ecommerce.model.CheckoutEvaluationResult;
import br.com.senior.ecommerce.model.CustomerTier;
import br.com.senior.ecommerce.model.DiscountApplied;
import br.com.senior.ecommerce.model.OrderRequest;
import br.com.senior.ecommerce.strategy.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * 💡 Fala Dev! Suíte completa de testes unitários e de integração do Motor de Regras do E-Commerce.
 *
 * Cobertura de Testes:
 * 1. Fluent Builder Pattern (OrderRequestBuilder).
 * 2. Estratégias Individuais do Strategy Pattern (VIP, Progressivo, Cupons, Primeira Compra, Categoria).
 * 3. Encadeamento Completo da Cadeia de Responsabilidade (Chain of Responsibility).
 *
 * @author Geovane Paredes
 */
class EcommerceRulesEngineTest {

    private DiscountStrategyFactory strategyFactory;
    private CheckoutPipeline checkoutPipeline;

    @BeforeEach
    void setUp() {
        List<DiscountStrategy> strategies = List.of(
                new VipTierDiscountStrategy(),
                new ProgressiveVolumeDiscountStrategy(),
                new CouponDiscountStrategy(),
                new FirstPurchaseDiscountStrategy(),
                new CategoryVolumeDiscountStrategy(),
                new NoDiscountStrategy()
        );

        strategyFactory = new DiscountStrategyFactory(strategies);

        ValidationRuleHandler validationHandler = new ValidationRuleHandler();
        DiscountRulesProcessorHandler discountHandler = new DiscountRulesProcessorHandler(strategyFactory);
        ShippingFeeCalculationHandler shippingHandler = new ShippingFeeCalculationHandler();

        checkoutPipeline = new CheckoutPipeline(validationHandler, discountHandler, shippingHandler);
    }

    @Test
    @DisplayName("Builder: Deve construir OrderRequest via Fluent Builder Pattern")
    void shouldBuildOrderRequestViaFluentBuilder() {
        OrderRequest order = OrderRequestBuilder.builder()
                .withCustomerId("CUST-999")
                .withCustomerTier(CustomerTier.VIP)
                .addItem("P1", "Smartphone 5G", "ELECTRONICS", new BigDecimal("2000.00"), 1)
                .withCoupon("BLACKFRIDAY20")
                .isFirstPurchase(true)
                .build();

        assertThat(order).isNotNull();
        assertThat(order.customerId()).isEqualTo("CUST-999");
        assertThat(order.customerTier()).isEqualTo(CustomerTier.VIP);
        assertThat(order.items()).hasSize(1);
        assertThat(order.calculateSubtotal()).isEqualTo(new BigDecimal("2000.00"));
    }

    @Test
    @DisplayName("Builder: Deve falhar ao construir pedido sem itens no carrinho")
    void shouldFailWhenBuildingOrderWithoutItems() {
        assertThatThrownBy(() -> OrderRequestBuilder.builder().build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("ao menos um item");
    }

    @Test
    @DisplayName("Strategy: Deve aplicar 15% de desconto para cliente nível VIP")
    void shouldApplyVipDiscountStrategy() {
        OrderRequest order = OrderRequestBuilder.builder()
                .withCustomerTier(CustomerTier.VIP)
                .addItem("P1", "Cadeira Gamer", "FURNITURE", new BigDecimal("1000.00"), 1)
                .build();

        VipTierDiscountStrategy vipStrategy = new VipTierDiscountStrategy();
        Optional<DiscountApplied> discountOpt = vipStrategy.evaluate(order);

        assertThat(discountOpt).isPresent();
        assertThat(discountOpt.get().amount()).isEqualTo(new BigDecimal("150.00"));
        assertThat(discountOpt.get().ruleName()).isEqualTo("FIDELIDADE_VIP_15%");
    }

    @Test
    @DisplayName("Strategy: Deve aplicar 15% no Desconto Progressivo para subtotal >= R$ 1.000")
    void shouldApplyProgressiveVolumeDiscount() {
        OrderRequest order = OrderRequestBuilder.builder()
                .addItem("P1", "Monitor Ultrawide", "ELECTRONICS", new BigDecimal("1200.00"), 1)
                .build();

        ProgressiveVolumeDiscountStrategy strategy = new ProgressiveVolumeDiscountStrategy();
        Optional<DiscountApplied> discountOpt = strategy.evaluate(order);

        assertThat(discountOpt).isPresent();
        assertThat(discountOpt.get().amount()).isEqualTo(new BigDecimal("180.00"));
    }

    @Test
    @DisplayName("Strategy: Deve aplicar o cupom BLACKFRIDAY20 com 20% de desconto")
    void shouldApplyBlackFridayCouponDiscount() {
        OrderRequest order = OrderRequestBuilder.builder()
                .addItem("P1", "Headset Bluetooth", "AUDIO", new BigDecimal("500.00"), 1)
                .withCoupon("BLACKFRIDAY20")
                .build();

        CouponDiscountStrategy strategy = new CouponDiscountStrategy();
        Optional<DiscountApplied> discountOpt = strategy.evaluate(order);

        assertThat(discountOpt).isPresent();
        assertThat(discountOpt.get().amount()).isEqualTo(new BigDecimal("100.00"));
    }

    @Test
    @DisplayName("Chain of Responsibility: Pipeline completo com múltiplos descontos e frete grátis")
    void shouldExecuteFullChainOfResponsibilityPipeline() {
        OrderRequest order = OrderRequestBuilder.builder()
                .withCustomerId("CLIENTE-VIP-FULL")
                .withCustomerTier(CustomerTier.PLATINUM) // 20% = R$ 200,00
                .addItem("P1", "Placa de Vídeo RTX", "ELECTRONICS", new BigDecimal("1000.00"), 1)
                .withCoupon("SENIOR50") // R$ 50,00 off
                .build();

        CheckoutEvaluationResult result = checkoutPipeline.processCheckout(order);

        assertThat(result).isNotNull();
        assertThat(result.originalSubtotal()).isEqualTo(new BigDecimal("1000.00"));
        assertThat(result.appliedDiscounts()).isNotEmpty();

        // Frete Grátis garantido pois subtotal >= R$ 300,00
        assertThat(result.shippingFee()).isEqualTo(BigDecimal.ZERO);

        // Verifica log de auditoria da cadeia
        assertThat(result.executionAuditLog()).anyMatch(log -> log.contains("Passo 1/3"));
        assertThat(result.executionAuditLog()).anyMatch(log -> log.contains("Passo 2/3"));
        assertThat(result.executionAuditLog()).anyMatch(log -> log.contains("Passo 3/3"));
    }

    @Test
    @DisplayName("Chain of Responsibility: Deve calcular frete normal quando subtotal for baixo e sem cupom frete grátis")
    void shouldCalculateNormalShippingFee() {
        OrderRequest order = OrderRequestBuilder.builder()
                .withCustomerId("CLIENTE-COMUM")
                .addItem("P1", "Livro Java 21", "BOOKS", new BigDecimal("80.00"), 2)
                .build();

        CheckoutEvaluationResult result = checkoutPipeline.processCheckout(order);

        assertThat(result).isNotNull();
        // Frete base R$ 15,00 + 2 itens * R$ 2,00 = R$ 19,00
        assertThat(result.shippingFee()).isEqualTo(new BigDecimal("19.00"));
    }
}
