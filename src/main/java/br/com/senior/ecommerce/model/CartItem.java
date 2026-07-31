package br.com.senior.ecommerce.model;

import java.math.BigDecimal;

/**
 * 💡 Item individual do carrinho de compras.
 *
 * Imutável através de Record do Java 21.
 *
 * @param id Código único do produto.
 * @param name Nome comercial do produto.
 * @param category Categoria funcional (ex: ELECTRONICS, BOOKS, CLOTHING).
 * @param unitPrice Preço unitário.
 * @param quantity Quantidade selecionada.
 *
 * @author Geovane Paredes
 */
public record CartItem(
        String id,
        String name,
        String category,
        BigDecimal unitPrice,
        int quantity
) {
    public BigDecimal getTotalPrice() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
