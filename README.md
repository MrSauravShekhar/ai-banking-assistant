# AI Banking Assistant

Ask questions about a fictional bank's policies and inspect the exact passages retrieved for each response. Account questions use separate, read-only tools with fixed sample data. This project reconstructs a learning exercise and has no connection to a real bank.

## Run locally

Install Docker with Compose. From the repository root, run the following commands in one terminal. The initial model downloads can take several minutes.

```bash
export DB_PASSWORD="$(openssl rand -hex 24)"
docker compose up -d --build --wait
docker compose exec ollama ollama pull all-minilm
docker compose exec ollama ollama pull qwen2.5:3b
```

Keep the same password for the lifetime of the database volume. Save it in a private local environment file if restarting across terminal sessions. Wait for the API to finish starting with `docker compose logs api`.

## Try it

```bash
base=http://localhost:8080/api/v1/ai
curl -fsS "$base/documents" -H 'Content-Type: application/json' \
  -d '{"source":"cards-v1","text":"Replacement debit cards cost INR 150. Delivery takes five working days."}'
curl -fsS "$base/ask" -H 'Content-Type: application/json' \
  -d '{"question":"How much does a replacement debit card cost?"}'
curl -fsS "$base/agent" -H 'Content-Type: application/json' \
  -d '{"question":"What is my available balance?"}'
```

The first request creates one chunk. The policy response should cite `[cards-v1#1]` and include the stored excerpt in `references`. The demo balance tool returns INR 12,500. Model wording and tool selection can vary.

## How it works

- Spring Boot validates each document and replaces its previous chunks in a single PostgreSQL transaction. Chunks contain up to 120 whitespace-separated words with a 20-word overlap.
- Spring AI calls Ollama for 384-dimensional embeddings. PostgreSQL ranks up to three passages using cosine similarity and English full-text search. The weights and similarity threshold are starting values for this demo.
- The policy endpoint skips generation when no passage qualifies. References are assembled by the server. Generated citations still need checking against the excerpts.
- The account endpoint exposes only two Spring AI tools, balance and transaction history. It cannot move money.
- An optional Python LangGraph CLI uses a simple keyword rule to choose an endpoint. For ambiguous questions, call the desired endpoint directly.

## Tests and optional CLI

Use Java 21, Maven 3.9 or the included wrapper, and Python 3.12.

```bash
./mvnw test
python3 -m venv .venv
source .venv/bin/activate
pip install -r agent/requirements.txt
python -m unittest discover -s agent
python agent/route.py "What is my balance?"
```

The tests run without model downloads. The last command requires the running API. Stop the services with `docker compose down`. Named volumes retain the models and policies.

## Scope

The API binds to localhost in Compose. Anyone with access can replace policies and query the sample account. Keep it local and use fictional documents only. Authentication, authorization, prompt-injection evaluation, audit logging, and production data controls remain outside this demo.
