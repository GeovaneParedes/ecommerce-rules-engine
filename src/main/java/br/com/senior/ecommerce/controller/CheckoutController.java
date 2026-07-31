package br.com.senior.ecommerce.controller;

import br.com.senior.ecommerce.chain.CheckoutPipeline;
import br.com.senior.ecommerce.model.CheckoutEvaluationResult;
import br.com.senior.ecommerce.model.DiscountApplied;
import br.com.senior.ecommerce.model.OrderRequest;
import br.com.senior.ecommerce.strategy.DiscountStrategy;
import br.com.senior.ecommerce.strategy.DiscountStrategyFactory;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 💡 Fala Dev! Controlador REST do Motor de Regras do E-Commerce.
 *
 * Expõe endpoints para:
 * 1. Avaliação completa de carrinho de compras (Descontos + Frete + Chain of Responsibility).
 * 2. Listagem de todas as estratégias ativas registradas na fábrica.
 * 3. Simulação direta de uma regra de desconto isolada.
 *
 * @author Geovane Paredes
 */
@RestController
@RequestMapping("/api/v1/checkout")
public class CheckoutController {

    private final CheckoutPipeline checkoutPipeline;
    private final DiscountStrategyFactory strategyFactory;

    public CheckoutController(CheckoutPipeline checkoutPipeline, DiscountStrategyFactory strategyFactory) {
        this.checkoutPipeline = checkoutPipeline;
        this.strategyFactory = strategyFactory;
    }

    /**
     * Avalia o carrinho de compras do cliente e executa todo o pipeline de regras (Chain of Responsibility + Strategy).
     */
    @PostMapping("/evaluate")
    public ResponseEntity<CheckoutEvaluationResult> evaluateCheckout(@RequestBody OrderRequest orderRequest) {
        CheckoutEvaluationResult result = checkoutPipeline.processCheckout(orderRequest);
        return ResponseEntity.ok(result);
    }

    /**
     * Lista todas as estratégias de desconto disponíveis no motor de regras ordenadas por prioridade.
     */
    @GetMapping("/rules")
    public ResponseEntity<List<Map<String, Object>>> listActiveRules() {
        List<Map<String, Object>> rules = strategyFactory.getAllOrderedStrategies().stream()
                .map(s -> Map.<String, Object>of(
                        "strategyName", s.getStrategyName(),
                        "priority", s.getPriority(),
                        "className", s.getClass().getSimpleName()
                ))
                .toList();

        return ResponseEntity.ok(rules);
    }

    /**
     * Simula a aplicação de uma estratégia específica em um pedido.
     */
    @PostMapping("/simulate-rule")
    public ResponseEntity<?> simulateSpecificRule(
            @RequestParam String strategyName,
            @RequestBody OrderRequest orderRequest
    ) {
        Optional<DiscountStrategy> strategyOpt = strategyFactory.getStrategy(strategyName);
        if (strategyOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Estratégia não encontrada",
                    "requestedStrategy", strategyName,
                    "availableStrategies", strategyFactory.getAllOrderedStrategies().stream().map(DiscountStrategy::getStrategyName).toList()
            ));
        }

        DiscountStrategy strategy = strategyOpt.get();
        Optional<DiscountApplied> discountOpt = strategy.evaluate(orderRequest);

        if (discountOpt.isPresent()) {
            return ResponseEntity.ok(Map.of(
                    "applied", true,
                    "discount", discountOpt.get()
            ));
        } else {
            return ResponseEntity.ok(Map.of(
                    "applied", false,
                    "message", "O pedido não atendeu aos critérios para a regra " + strategyName
            ));
        }
    }
}
