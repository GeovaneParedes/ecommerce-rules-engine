package br.com.senior.ecommerce.chain;

import br.com.senior.ecommerce.model.DiscountApplied;
import br.com.senior.ecommerce.model.OrderRequest;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 💡 Fala Dev! Handler base para o Chain of Responsibility Pattern.
 *
 * Cada etapa da cadeia (Validação -> Descontos -> Frete -> Consolidação) encapsula sua regra
 * e pode decidir interromper a execução da cadeia (Short-Circuit) se necessário.
 *
 * @author Geovane Paredes
 */
public abstract class CheckoutRuleHandler {

    protected CheckoutRuleHandler nextHandler;

    public CheckoutRuleHandler setNext(CheckoutRuleHandler nextHandler) {
        this.nextHandler = nextHandler;
        return nextHandler;
    }

    public abstract void handle(CheckoutContext context);

    protected void doNext(CheckoutContext context) {
        if (nextHandler != null) {
            nextHandler.handle(context);
        }
    }

    /**
     * Contexto mutável transient utilizado durante a passagem pela cadeia de responsabilidade.
     */
    public static class CheckoutContext {
        private final OrderRequest orderRequest;
        private BigDecimal originalSubtotal;
        private BigDecimal shippingFee = BigDecimal.ZERO;
        private final List<DiscountApplied> appliedDiscounts = new ArrayList<>();
        private final List<String> auditLogs = new ArrayList<>();
        private boolean isAborted = false;
        private String abortReason;

        public CheckoutContext(OrderRequest orderRequest) {
            this.orderRequest = orderRequest;
            this.originalSubtotal = orderRequest.calculateSubtotal();
        }

        public OrderRequest getOrderRequest() { return orderRequest; }
        public BigDecimal getOriginalSubtotal() { return originalSubtotal; }
        public BigDecimal getShippingFee() { return shippingFee; }
        public void setShippingFee(BigDecimal shippingFee) { this.shippingFee = shippingFee; }
        public List<DiscountApplied> getAppliedDiscounts() { return appliedDiscounts; }
        public void addDiscount(DiscountApplied discount) { this.appliedDiscounts.add(discount); }
        public List<String> getAuditLogs() { return auditLogs; }
        public void addAuditLog(String log) { this.auditLogs.add(log); }
        public boolean isAborted() { return isAborted; }
        public String getAbortReason() { return abortReason; }
        public void abort(String reason) {
            this.isAborted = true;
            this.abortReason = reason;
            addAuditLog("Cadeia abortada: " + reason);
        }

        public BigDecimal calculateTotalDiscounts() {
            return appliedDiscounts.stream()
                    .map(DiscountApplied::amount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        public BigDecimal calculateFinalAmount() {
            BigDecimal total = originalSubtotal.subtract(calculateTotalDiscounts()).add(shippingFee);
            return total.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : total;
        }
    }
}
