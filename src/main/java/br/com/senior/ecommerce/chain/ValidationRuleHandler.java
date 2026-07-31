package br.com.senior.ecommerce.chain;

import br.com.senior.ecommerce.model.CartItem;
import br.com.senior.ecommerce.model.OrderRequest;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * 💡 Passo 1 do Chain of Responsibility: Validação de Dados do Pedido.
 *
 * Garante integridade do carrinho (preços não negativos, quantidades > 0).
 *
 * @author Geovane Paredes
 */
@Component
public class ValidationRuleHandler extends CheckoutRuleHandler {

    @Override
    public void handle(CheckoutContext context) {
        OrderRequest order = context.getOrderRequest();

        if (order.items() == null || order.items().isEmpty()) {
            context.abort("O carrinho de compras não contém nenhum item.");
            return;
        }

        for (CartItem item : order.items()) {
            if (item.unitPrice() == null || item.unitPrice().compareTo(BigDecimal.ZERO) < 0) {
                context.abort("Item com preço inválido: " + item.name());
                return;
            }
            if (item.quantity() <= 0) {
                context.abort("Item com quantidade menor ou igual a zero: " + item.name());
                return;
            }
        }

        context.addAuditLog("Passo 1/3: Validação de integridade do pedido concluída com sucesso.");
        doNext(context);
    }
}
