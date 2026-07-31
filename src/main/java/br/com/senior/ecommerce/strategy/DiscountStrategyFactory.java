package br.com.senior.ecommerce.strategy;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 💡 Fala Dev! Factory Pattern combinado com Spring IoC Bean Discovery.
 *
 * Como funciona a Mágica?
 * Em vez de termos um bloco gigantesco de `switch(strategyType)` com instanciações manuais (`new VipDiscount()`),
 * o Spring injeta automaticamente TODAS as implementações de `DiscountStrategy` nesta classe.
 *
 * Se amanhã outro desenvolvedor criar uma classe `BlackFridayFlashDiscountStrategy implements DiscountStrategy` com `@Component`,
 * esta fábrica automaticamente descobrirá e registrará a nova estratégia SEM PRECISAR DE NENHUMA ALTERAÇÃO NESTE CÓDIGO!
 *
 * @author Geovane Paredes
 */
@Component
public class DiscountStrategyFactory {

    private static final Logger log = LoggerFactory.getLogger(DiscountStrategyFactory.class);

    private final Map<String, DiscountStrategy> strategyMap;
    private final List<DiscountStrategy> orderedStrategies;

    public DiscountStrategyFactory(List<DiscountStrategy> strategies) {
        this.orderedStrategies = strategies.stream()
                .sorted(Comparator.comparingInt(DiscountStrategy::getPriority))
                .collect(Collectors.toList());

        this.strategyMap = new HashMap<>();
        for (DiscountStrategy s : strategies) {
            this.strategyMap.put(s.getStrategyName().toUpperCase(), s);
        }

        log.info("DiscountStrategyFactory inicializada com {} estratégias descobertas via Spring IoC.", strategies.size());
    }

    /**
     * Retorna uma estratégia específica pelo nome.
     */
    public Optional<DiscountStrategy> getStrategy(String strategyName) {
        if (strategyName == null) return Optional.empty();
        return Optional.ofNullable(strategyMap.get(strategyName.trim().toUpperCase()));
    }

    /**
     * Retorna todas as estratégias registradas ordenadas por prioridade.
     */
    public List<DiscountStrategy> getAllOrderedStrategies() {
        return List.copyOf(orderedStrategies);
    }
}
