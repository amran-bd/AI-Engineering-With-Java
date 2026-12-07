# Spring AI RAG and LangChain4j Service Demo

A Spring Boot service demonstrating retrieval-augmented generation (RAG) with LangChain4j, plus a tool-enabled fraud assessment endpoint. It uses an OpenAI-compatible chat and embedding API (configured by default for OpenRouter), and can store knowledge embeddings in memory or PostgreSQL with pgvector.

## Requirements

- Java 25
- An API key for the configured OpenAI-compatible provider
- Docker Compose only if you want to run with PostgreSQL/pgvector

## Configuration

The default configuration is in `src/main/resources/application.yml`:

| Setting | Default |
| --- | --- |
| Provider base URL | `https://openrouter.ai/api/v1` |
| Chat model | `openrouter/free` |
| Embedding model | `nvidia/nemotron-3.5-embed-1b:free` |
| Embedding dimensions | `2048` |
| HTTP port | `8080` |

Set `OPEN_ROUTE_API_KEY` before starting the application. The base URL, models, RAG chunking and retrieval settings, cache size and TTL, and pgvector connection values can be overridden with Spring configuration/environment variables. For example:

```bash
export OPEN_ROUTE_API_KEY="your-api-key"
export APP_AI_CHAT_MODEL="your-provider-chat-model"
export APP_AI_EMBEDDING_MODEL="your-provider-embedding-model"
```

The selected embedding model must support 2048 dimensions, or the configured embedding dimension must be changed to match both the model and vector store.

## Vector store profiles

The profile name in this codebase is **`pgvector`**. There is no profile named `vgvector`.

### No profile (default)

When no Spring profile is active, the service uses LangChain4j's in-memory embedding store. This needs no database and is useful for local development. Knowledge files are embedded when the application starts, so the store is empty again after each restart and is not shared across application instances.

```bash
export OPEN_ROUTE_API_KEY="your-api-key"
./mvnw spring-boot:run
```

### `pgvector` profile

The `pgvector` profile uses PostgreSQL with the pgvector extension. Start the database and application together with Docker Compose:

```bash
export OPEN_ROUTE_API_KEY="your-api-key"
docker compose up --build
```

Compose sets `SPRING_PROFILES_ACTIVE=pgvector` and connects the app to the `pgvector` service. To run the app outside Compose against a local PostgreSQL instance, start the database yourself and activate the profile:

```bash
export OPEN_ROUTE_API_KEY="your-api-key"
export SPRING_PROFILES_ACTIVE=pgvector
./mvnw spring-boot:run
```

Connection defaults are host `localhost`, port `5432`, database `knowledge`, user `postgres`, and password `postgres`. Override them with `PGVECTOR_HOST`, `PGVECTOR_PORT`, `PGVECTOR_DB`, `PGVECTOR_USER`, and `PGVECTOR_PASSWORD` as needed. The pgvector store currently drops and recreates its `knowledge_base` table at startup, then the application re-ingests the bundled knowledge files. Do not use that setting when you need the database contents retained between starts.

## Run locally

```bash
export OPEN_ROUTE_API_KEY="your-api-key"
./mvnw spring-boot:run
```

To build a runnable jar:

```bash
./mvnw package
java -jar target/spring-ai-rag-langchain4j-service-demo-1.0.0.jar
```

## HTTP API

### Ask the knowledge assistant

`POST /api/assistant/chat`

```bash
curl -X POST http://localhost:8080/api/assistant/chat \
  -H 'Content-Type: application/json' \
  -d '{"question":"What does the remote work policy say?"}'
```

Example response:

```json
{"answer":"..."}
```

The assistant retrieves relevant chunks from the text files under `src/main/resources/knowledge/`. Repeated normalized questions are cached in memory (default: up to 10,000 entries for one hour). A cache hit avoids another chat-model call.

### Assess a transaction for fraud

`POST /api/fraud/assess`

```bash
curl -X POST http://localhost:8080/api/fraud/assess \
  -H 'Content-Type: application/json' \
  -d '{
    "customerId":"C-1001",
    "amount":25000,
    "currency":"USD",
    "country":"US",
    "deviceId":"unknown-device"
  }'
```

The fraud analyst can call customer lookup tools backed by the demo in-memory data in `CustomerRepository`. The response is a structured assessment with `riskLevel` (`LOW`, `MEDIUM`, or `HIGH`), `confidence`, `reason`, and `recommendation`. This is demonstration data and logic, not a production fraud decision system.

## Monitoring

Spring Boot Actuator exposes:

- `GET /actuator/health`
- `GET /actuator/metrics`
- `GET /actuator/prometheus`

The Prometheus endpoint includes LLM input and output token counters when the provider returns token usage.

## Knowledge ingestion

At startup, `KnowledgeIngestor` reads `classpath:knowledge/*.txt`, splits documents into chunks (default 500 characters with 50-character overlap), embeds them, and writes them to the active vector store. Retrieval defaults to at most four results with a minimum relevance score of `0.5`. The ingestion behavior and RAG settings are configurable in `application.yml`.

## Project structure

- `ai/` — assistant and fraud analyst interfaces and structured assessment model
- `config/` — AI model, properties, and profile-specific vector-store configuration
- `domain/` — customer and transaction models and demo tool data
- `rag/` — startup knowledge ingestion
- `service/` — assistant response caching
- `web/` — REST controllers
- `metrics/` — LLM token usage metrics
