# 🛒 E-Commerce Rules Engine (Design Patterns & Clean Architecture)

[![Java 21 CI Pipeline](https://github.com/GeovaneParedes/ecommerce-rules-engine/actions/workflows/ci.yml/badge.svg)](https://github.com/GeovaneParedes/ecommerce-rules-engine/actions/workflows/ci.yml)
[![Java 21](https://img.shields.io/badge/Java-21-orange.svg)](https://www.oracle.com/java/technologies/downloads/#java21)
[![Spring Boot 3.3](https://img.shields.io/badge/Spring_Boot-3.3.0-green.svg)](https://spring.io/projects/spring-boot)
[![Docker](https://img.shields.io/badge/Docker-Multi--stage-blue.svg)](https://www.docker.com/)

> **Motor de Regras de Checkout, Descontos Dinâmicos e Frete de Alta Manutenibilidade**  
> Projetado para resolver a complexidade de regras de negócio em e-commerces corporativos sem transformar o sistema em um bloco ilegível de `if/else`, utilizando **Strategy Pattern**, **Factory Pattern com Spring IoC**, **Chain of Responsibility** e **Fluent Builder Pattern**.

---

## 🛠️ Tecnologias & Padrões de Arquitetura

- **Java 21** (Records, Sealed Types, Switch Expressions)
- **Spring Boot 3.3.0** (IoC / Bean Discovery & REST Web)
- **JUnit 5 & AssertJ** para suíte de testes unitários e de integração
- **Docker & Docker Compose** (Multi-stage build com usuário `appuser` não-root)

---

## 💡 Por que este projeto é um diferencial de Engenharia Sênior?

Em plataformas de E-Commerce reais (ex: Mercado Livre, Amazon, Magalu), o checkout precisa avaliar dinamicamente dezenas de regras combinadas:
1. O cliente é Nível VIP ou Platinum?
2. A compra é elegível ao Desconto Progressivo por volume?
3. Há um cupom promocional ativo ("BLACKFRIDAY20", "SENIOR50")?
4. É a primeira compra do usuário?
5. O carrinho atinge o valor mínimo para Frete Grátis ou taxa base por volume de itens?

### ❌ O Problema do Código Legado
Sem padrões de projeto, todas essas validações terminam em um método gigantesco de 1.500 linhas coalhado de `if (cliente.isVip()) { ... } else if (cupom != null) { ... }`. Alterar uma regra exige alterar a mesma classe gigante, aumentando drasticamente o risco de *regressões catastróficas* em produção.

### 🚀 A Solução Aplicada (Design Patterns puramente desacoplados)

1. **Strategy Pattern:** Cada regra de desconto é uma classe isolada e independente ([VipTierDiscountStrategy.java](file:///home/devgege/Documentos/ecommerce-rules-engine/src/main/java/br/com/senior/ecommerce/strategy/VipTierDiscountStrategy.java), [CouponDiscountStrategy.java](file:///home/devgege/Documentos/ecommerce-rules-engine/src/main/java/br/com/senior/ecommerce/strategy/CouponDiscountStrategy.java), etc.) que implementa a interface `DiscountStrategy`.
2. **Factory Pattern + Spring IoC Discovery:** A fábrica ([DiscountStrategyFactory.java](file:///home/devgege/Documentos/ecommerce-rules-engine/src/main/java/br/com/senior/ecommerce/strategy/DiscountStrategyFactory.java)) injeta e descobre automaticamente qualquer nova regra anotada com `@Component` sem necessidade de modificação.
3. **Chain of Responsibility Pattern:** O pipeline ([CheckoutPipeline.java](file:///home/devgege/Documentos/ecommerce-rules-engine/src/main/java/br/com/senior/ecommerce/chain/CheckoutPipeline.java)) executa a sequência encadeada (`Validation -> Discounts -> Shipping`) com suporte a interrupção prematura (*Short-Circuit*).
4. **Fluent Builder Pattern:** Construtor seguro ([OrderRequestBuilder.java](file:///home/devgege/Documentos/ecommerce-rules-engine/src/main/java/br/com/senior/ecommerce/builder/OrderRequestBuilder.java)) garantindo imutabilidade e validação fluida dos pedidos.

---

## 📑 Endpoints da API

Base URL: `http://localhost:8082/api/v1/checkout`

| Método | Endpoint | Descrição | Exemplo de Payload |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/checkout/evaluate` | Avaliação completa do carrinho (Descontos + Frete + Audit) | JSON `OrderRequest` |
| `GET` | `/api/v1/checkout/rules` | Lista todas as regras/estratégias ativas e prioridades | N/A |
| `POST` | `/api/v1/checkout/simulate-rule` | Simula aplicação de uma regra específica | `?strategyName=VIP_TIER_DISCOUNT` |
| `GET` | `/actuator/health` | Health Check do Spring Boot Actuator | N/A |

---

## 📥 Exemplo de Payload & Resposta

### Exemplo de Requisição (`POST /api/v1/checkout/evaluate`)
```json
{
  "customerId": "CUST-9988",
  "customerTier": "VIP",
  "couponCode": "SENIOR50",
  "shippingZipCode": "01000-000",
  "isFirstPurchase": false,
  "items": [
    {
      "id": "PROD-100",
      "name": "Placa de Vídeo RTX 4090",
      "category": "ELECTRONICS",
      "unitPrice": 1000.00,
      "quantity": 1
    }
  ]
}
```

### Exemplo de Resposta Consolidada
```json
{
  "customerId": "CUST-9988",
  "timestamp": "2026-07-30T22:00:00Z",
  "originalSubtotal": 1000.00,
  "shippingFee": 0.00,
  "totalDiscountSum": 200.00,
  "finalPayableAmount": 800.00,
  "appliedDiscounts": [
    {
      "ruleName": "FIDELIDADE_VIP_15%",
      "strategyType": "VIP_TIER_DISCOUNT",
      "amount": 150.00,
      "description": "Desconto exclusivo de 15% para cliente nível VIP"
    },
    {
      "ruleName": "CUPOM_SENIOR50",
      "strategyType": "COUPON_DISCOUNT",
      "amount": 50.00,
      "description": "Cupom especial R$ 50,00 OFF"
    }
  ],
  "executionAuditLog": [
    "Passo 1/3: Validação de integridade do pedido concluída com sucesso.",
    "Desconto Aplicado -> [FIDELIDADE_VIP_15%]: R$ 150.00 (Desconto exclusivo de 15% para cliente nível VIP)",
    "Desconto Aplicado -> [CUPOM_SENIOR50]: R$ 50.00 (Cupom especial R$ 50,00 OFF)",
    "Passo 2/3: Aplicados 2 desconto(s) no total de R$ 200.00.",
    "Passo 3/3: Frete Grátis concedido (Subtotal >= R$ 300,00)."
  ]
}
```

---

## 🚀 Como Executar Localmente

### 1. Subir com Docker Compose
```bash
docker compose up --build -d
```
A API estará disponível na porta `8082`.

### 2. Executar os Testes Automatizados (JUnit 5 / Maven)
```bash
docker run --rm -v $(pwd):/app -w /app maven:3.9.6-eclipse-temurin-21 mvn clean test
```

---

## 🧹 Finalizando e Parando os Serviços
```bash
docker compose down
```
