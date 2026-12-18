# GuestMind Backend

Backend for **GuestMind**, an AI concierge for hotels. Guests ask questions in a chat (opening hours, breakfast, things to do nearby), and the assistant answers from the hotel's own documents using retrieval-augmented generation (RAG).

The chat frontend lives in [guestmind-frontend](https://github.com/florian-pesco/guestmind-frontend). One deployment serves several hotels (tenants), and each hotel only gets answers from its own documents.

## How it works

```text
Guest question (frontend)
        |
        v
POST /api/chat  { message, tenantID }
        |
        v
Cohere embedding of the question
        |
        v
pgvector similarity search on Neon Postgres, filtered by tenantID (top 5 chunks)
        |
        v
Prompt = system instructions + retrieved hotel context + question
        |
        v
Cohere Command A generates the answer (in the guest's language)
        |
        +--> answer returned to the frontend
        +--> prompt and answer logged to Supabase (async, per tenant)
```

Hotel documents are added with `POST /api/upload`. The text is split into 500-character chunks with 50 characters of overlap, embedded with Cohere and stored in the `tenant_documents` table.

## Tech stack

| Area | Technology |
|---|---|
| Framework | Java 21, Spring Boot 3.4 (Web, Data JPA, WebFlux client) |
| LLM and embeddings | Cohere `command-a-03-2025`, `embed-english-light-v3.0` via LangChain4j and the Cohere Java SDK |
| Vector store | PostgreSQL with pgvector, hosted on Neon |
| Logging and tenants | Supabase (REST API) |
| Deployment | Docker (multi-stage Maven build) |

## API

| Method | Path | Body | Description |
|---|---|---|---|
| `POST` | `/api/chat` | JSON `{ "message": "...", "tenantID": "1" }` | Answers a guest question for one hotel. Returns `{ "response": "..." }`. |
| `POST` | `/api/upload` | multipart `file` (plain text) | Chunks, embeds and stores a document in the vector store. |

## Project structure

```text
src/main/java/com/example/aiconcierge/
├── controller/
│   ├── CohereController.java       # POST /api/chat
│   └── FileController.java         # POST /api/upload
├── service/
│   ├── CohereChatService.java      # builds the RAG prompt, calls Cohere chat
│   ├── CohereEmbeddingService.java # chunking, embedding, tenant-filtered search
│   └── PromptLoggingService.java   # logs questions and answers to Supabase
└── configuration/
    ├── CohereConfig.java           # Cohere API key and embedding model
    ├── NeonConfig.java             # pgvector embedding store on Neon
    ├── SupabaseConfig.java         # Supabase REST client
    └── WebConfig.java              # CORS for the frontend
```

## Running locally

Prerequisites: Java 21, a Postgres database with the pgvector extension (for example Neon), a Supabase project and a Cohere API key.

Set these environment variables:

| Variable | Purpose |
|---|---|
| `COHERE_API_KEY` | Cohere API key |
| `SPRING_DATASOURCE_URL` | JDBC URL, e.g. `jdbc:postgresql://<host>/<db>` |
| `SPRING_DATASOURCE_USERNAME` | Database user |
| `SPRING_DATASOURCE_PASSWORD` | Database password |
| `SUPABASE_URL` | Supabase project URL |
| `SUPABASE_KEY` | Supabase key used for prompt logging |

Then start the app:

```bash
./mvnw spring-boot:run
```

Or with Docker:

```bash
docker build -t guestmind-backend .
docker run -p 8080:8080 --env-file .env guestmind-backend
```

The API is then available at `http://localhost:8080/api`. CORS allows `http://localhost:3000` and the deployed frontend.

## Status and known limitations

This was a prototype, built in summer 2025 and used for a demo hotel. Things I would change before real production use:

- `/api/upload` has no authentication, and it stores chunks without the `tenantID` metadata that the chat search filters on.
- `spring.jpa.hibernate.ddl-auto=update` and `show-sql=true` are on. A production setup would use migrations (Flyway) and quieter logging.
- The system prompt is hard-coded in `CohereChatService`, and there are almost no automated tests yet.
