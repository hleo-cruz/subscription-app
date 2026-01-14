# 📺 Sistema de Assinaturas – Desafio Técnico

## 🎯 Objetivo

Desenvolver uma API para gerenciamento de assinaturas de um serviço de streaming, contemplando criação de usuários, gerenciamento de assinaturas, renovação automática, cancelamento e histórico de alterações.
O foco do projeto é demonstrar **boas práticas de arquitetura**, **clareza de código**, **resiliência** e **aderência às regras de negócio**.

---

## 🧱 Stack Tecnológica

* Java 21
* Spring Boot 3
* Spring Web
* Spring Data JPA
* PostgreSQL
* Flyway
* Redis (lock distribuído)
* RabbitMQ (processamento assíncrono)
* Docker / Docker Compose
* Swagger (springdoc-openapi)
* Lombok
* Testes com JUnit 5 e Mockito

---

## 🏗️ Arquitetura

* Monólito bem modularizado (escopo do desafio não justifica microsserviços)
* Separação clara de responsabilidades por pacote:

    * `controller`
    * `service`
    * `repository`
    * `domain` (model + enums)
    * `scheduler`
    * `consumer / producer`
    * `config`
* Controllers finos (apenas orquestração HTTP)
* Regras de negócio concentradas nos services
* DTOs e Mappers para evitar vazamento de domínio
* Sem overengineering

---

## 📦 Domínio

### User

* `id (UUID)`
* `name`
* `email`
* `document` (único)
* `age`

### Plan

* `id (UUID)`
* `description` (BASICO, PREMIUM, FAMILIA)
* `monthlyPrice`
* `status`

### Subscription

* `id (UUID)`
* `user`
* `plan`
* `startDate`
* `endDate`
* `status` (`ACTIVE`, `RENEW_BLOCKED`, `CANCELED`, `SUSPENDED`)
* `retryCount`

### SubscriptionHistory

* `id`
* `subscriptionId`
* `date`
* `status`

---

## 🔁 Fluxos Implementados

### Criar usuário

* `POST /users`

### Listar planos

* `GET /plans`
* Planos são previamente criados via Flyway (seed):

    * BASICO – 19.90
    * PREMIUM – 39.90
    * FAMILIA – 59.90

### Criar assinatura

* `POST /subscriptions`
* Regra: apenas **1 assinatura ativa por usuário**

### Cancelar assinatura

* `PATCH /subscriptions/{id}/cancel`
* Altera status para `RENEW_BLOCKED`
* Usuário mantém acesso até o fim do ciclo

### Renovação automática

* Scheduler diário identifica assinaturas vencendo no dia
* Query com `FOR UPDATE SKIP LOCKED` garante concorrência segura
* Evento publicado no RabbitMQ
* Consumer processa com lock distribuído via Redis
* Integração com serviço de pagamento fake
* Em sucesso: renova assinatura e grava histórico
* Em falha: incrementa retry
* Após 3 falhas: assinatura é suspensa (`SUSPENDED`)

### Finalização de cancelamentos

* Scheduler identifica assinaturas `RENEW_BLOCKED` vencidas
* Atualiza status para `CANCELED`
* Histórico gravado

---

## 🔒 Concorrência e Resiliência

* Scheduler + banco de dados garantem **claim único** (`FOR UPDATE SKIP LOCKED`)
* RabbitMQ desacopla execução da renovação
* Redis garante idempotência no consumo
* Arquitetura preparada para múltiplas instâncias da aplicação

---

## 🧪 Testes

* Testes unitários focados em regras de negócio
* Dependências externas (Redis e Rabbit) isoladas nos testes

```bash
mvn clean test
```

---

## ▶️ Como Executar o Projeto

```bash
docker compose up --build -d
```

Serviços disponíveis:

* API: [http://localhost:8080](http://localhost:8080)
* Swagger: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

---

## 📌 Decisões Arquiteturais Importantes

* **Monólito**: reduz complexidade para o escopo do desafio
* **Redis + DB Lock**: camadas complementares para concorrência e idempotência
* **Sem interfaces desnecessárias**: abstrações apenas quando há múltiplas implementações
* **DTOs na borda da aplicação**: evita acoplamento da API ao domínio

---

## ✅ Status Final

* Projeto funcional e testado end-to-end
* Aderente a todas as regras do desafio
* Com diferenciais técnicos claros
* Pronto para avaliação

---

## 🧠 Observação Final

Este projeto foi desenvolvido priorizando clareza, qualidade de código e aderência às regras de negócio, evitando complexidade desnecessária e decisões arquiteturais prematuras.
