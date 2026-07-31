package br.com.senior.ecommerce;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 💡 Fala Dev! Ponto de entrada do Motor de Regras de E-Commerce (Ecommerce Rules Engine).
 *
 * Esta aplicação demonstra o uso avançado de Padrões de Projeto (Design Patterns) corporativos:
 * 1. **Strategy Pattern:** Estratégias dinâmicas e permutáveis de desconto e frete.
 * 2. **Factory Pattern com Spring Bean Discovery:** Descoberta e injeção automática de estratégias via Spring IoC Container.
 * 3. **Chain of Responsibility Pattern:** Pipeline encadeado de regras de validação, descontos e cálculo de frete.
 * 4. **Fluent Builder Pattern:** Construção fluida e segura de pedidos para evitar antipadrões de construtores telescópicos.
 *
 * @author Geovane Paredes
 */
@SpringBootApplication
public class EcommerceRulesApplication {

    public static void main(String[] args) {
        SpringApplication.run(EcommerceRulesApplication.class, args);
    }
}
