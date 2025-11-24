# 🎮 Game Collection API

API RESTful desenvolvida com **Java** e **Quarkus** para gerenciamento de coleções de jogos pessoais.
O projeto serve como uma implementação de referência para arquitetura backend moderna, focando em segurança, confiabilidade e boas práticas.

---

## 🚀 Tecnologias

* **Core:** Java 17+, Quarkus, Hibernate ORM (Panache).
* **Banco de Dados:** H2 (In-memory).
* **Qualidade:** Jakarta Validation, JUnit.
* **Documentação:** OpenAPI (Swagger UI).

---

## ⚡ Funcionalidades Avançadas

Além do CRUD padrão, esta API implementa:

| Recurso | Descrição |
| :--- | :--- |
| **Autenticação por API Key** | Segurança via header `X-API-KEY` para operações de escrita. |
| **Idempotência** | Previne duplicidade em POSTs usando o header `Idempotency-Key`. |
| **Rate Limiting** | Limita clientes a 10 requisições/minuto (Retorna `429 Too Many Requests`). |
| **Versionamento** | Suporte a múltiplas versões via URL (`/api/v1` e `/api/v2`). |
| **HATEOAS** | Navegabilidade fluida com links dinâmicos nas respostas. |
| **Tratamento de Erros** | Respostas de erro padronizadas em JSON (RFC 7807 style). |

---

## 🛠️ Como Rodar

1.  **Clone o repositório** e acesse a pasta.
2.  **Execute** o comando de desenvolvimento:

    ```bash
    # Windows
    .\mvnw quarkus:dev

    # Linux / Mac
    ./mvnw quarkus:dev
    ```

3.  **Acesse:**
    * **API:** `http://localhost:8080`
    * **Documentação (Swagger):** `http://localhost:8080/q/swagger-ui`

---

## 📖 Guia de Uso Rápido

### 1. Autenticação (Primeiros Passos)
A API é pública para leitura (`GET`), mas protegida para escrita (`POST`, `PUT`, `DELETE`).

1.  **Crie um Usuário** (Acesso Público):
    `POST /usuarios`
    ```json
    { "nome": "Dev", "email": "dev@exemplo.com" }
    ```

2.  **Gere sua API Key**:
    `POST /usuarios/{id}/apikey`
    * **Resposta:** `{"apiKey": "550e8400-e29b-..."}`

3.  **Use a Chave**:
    Em requisições protegidas, adicione o Header:
    `X-API-KEY: sua-chave-aqui`

---

### 2. Recursos Principais

#### 👤 Usuários
* `GET /usuarios` - Lista todos.
* `GET /usuarios/search?email=...` - Busca por email.

#### 🎮 Jogos (Versionado)
* `GET /api/v1/jogos` - Listagem padrão.

* `POST /api/v1/jogos` - Adicionar jogo (**Requer API Key**).

    * *Suporta Idempotência:* Envie o header `Idempotency-Key: uuid-unico` para evitar criações duplicadas.
* `GET /api/v1/jogos/status/{status}` - Filtra por: `JOGANDO`, `ZERADO`, `NAO_JOGADO`.

#### 🕹️ Plataformas
* `GET /plataformas` - Lista consoles disponíveis.
* `POST /plataformas` - Cadastra novo console (**Requer API Key**).

---

## 🛡️ Códigos de Status e Erros

A API retorna códigos HTTP precisos. Em caso de erro, o corpo da resposta segue este padrão:

```json
{
  "titulo": "Erro de Validação",
  "status": 400,
  "detalhe": "Dados inválidos.",
  "violacoes": ["O email é obrigatório"]
}