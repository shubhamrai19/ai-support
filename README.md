# AI Customer Support Agent for E-commerce

A Spring Boot backend that authenticates customers, fetches order/product/FAQ data, and uses **Google Gemini** (via **LangChain4j**) to answer natural-language support questions.

## Tech stack

- Java 21, Spring Boot 3.5, Spring Security (JWT), Spring Data JPA
- PostgreSQL, Flyway, Redis, Docker
- LangChain4j + Gemini API
- JUnit 5, Mockito

## Prerequisites

- Java 21+
- Docker (for PostgreSQL and Redis)
- [Free Gemini API key](https://aistudio.google.com/apikey)

## Quick start

### 1. Start infrastructure

```bash
docker compose up -d postgres redis
```

### 2. Configure environment

Copy `.env.example` to `.env` and set your Gemini key:

```bash
cp .env.example .env
# Edit GEMINI_API_KEY and JWT_SECRET
```

Or export variables directly:

```bash
export GEMINI_API_KEY=your-key-here
export JWT_SECRET=change-me-to-a-long-random-secret-key-at-least-256-bits
```

### 3. Run the application

```bash
./gradlew bootRun
```

Server starts at `http://localhost:8080`.

### 4. Run tests

```bash
./gradlew test
```

### 5. Run everything with Docker

```bash
export GEMINI_API_KEY=your-key-here
export JWT_SECRET=your-jwt-secret
docker compose up --build
```

## Demo account

After Flyway migrations run, a demo user is seeded:

| Email | Password |
|-------|----------|
| `demo@shop.com` | `password` |

## API endpoints

Base path: `/api`

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| POST | `/register` | Public | Create account |
| POST | `/login` | Public | Get JWT token |
| GET | `/orders` | JWT | List your orders |
| GET | `/orders/{id}` | JWT | Order details |
| GET | `/products` | Public | Product catalog |
| GET | `/faq` | Public | FAQ list |
| POST | `/chat` | JWT | AI support chat |

### Register

```bash
curl -X POST http://localhost:8080/api/register \
  -H "Content-Type: application/json" \
  -d '{"email":"user@shop.com","password":"password123","fullName":"Test User"}'
```

### Login

```bash
curl -X POST http://localhost:8080/api/login \
  -H "Content-Type: application/json" \
  -d '{"email":"demo@shop.com","password":"password"}'
```

Save the `token` from the response.

### List orders

```bash
curl http://localhost:8080/api/orders \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### Get order by ID

```bash
curl http://localhost:8080/api/orders/1 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### List products

```bash
curl "http://localhost:8080/api/products?category=laptop&maxPrice=70000"
```

### List FAQs

```bash
curl "http://localhost:8080/api/faq?category=returns"
```

### Chat with AI support

```bash
curl -X POST http://localhost:8080/api/chat \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"message":"Where is my order?"}'
```

### Example chat prompts

- `"Where is my order?"`
- `"I want to return my shoes."`
- `"When will my refund arrive?"`
- `"Recommend a laptop under ₹70,000."`

## How it works

1. **Authentication** — JWT secures `/orders` and `/chat`.
2. **Context gathering** — LangChain4j `@Tool` methods fetch orders, products, and FAQs from PostgreSQL (scoped to the logged-in user).
3. **AI response** — Gemini generates a natural-language answer using tool results and a system prompt.
4. **Memory** — Redis stores short-term chat history per user for multi-turn conversations.
5. **Logging** — Every chat interaction is saved to the `chat_history` table.

## Project structure

```
src/main/java/com/ecommerce/support/
├── ai/           # LangChain4j agent and tools
├── config/       # Security, Redis, AI memory
├── controller/   # REST endpoints
├── entity/       # JPA entities
├── repository/   # Spring Data repositories
├── service/      # Business logic
└── security/     # JWT filter and utilities
```

## Environment variables

| Variable | Default | Description |
|----------|---------|-------------|
| `DB_URL` | `jdbc:postgresql://localhost:5432/support_db` | PostgreSQL JDBC URL |
| `DB_USER` | `support` | Database user |
| `DB_PASSWORD` | `support` | Database password |
| `REDIS_HOST` | `localhost` | Redis host |
| `REDIS_PORT` | `6379` | Redis port |
| `JWT_SECRET` | (required in prod) | HMAC secret for JWT |
| `JWT_EXPIRATION_MS` | `86400000` | Token TTL (24h) |
| `GEMINI_API_KEY` | (required) | Google Gemini API key |
| `GEMINI_MODEL` | `gemini-2.0-flash` | Gemini model name |

## License

Apache 2.0 (dependencies may have their own licenses).
