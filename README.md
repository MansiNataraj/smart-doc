# SmartDoc

[![CI](https://github.com/MansiNataraj/smart-doc/actions/workflows/ci.yml/badge.svg)](https://github.com/MansiNataraj/smart-doc/actions/workflows/ci.yml)

Ask questions about your PDFs. Upload documents, chat with them, and get answers with **citations** that point to the exact document, page and chunk used.

## Features
- Full RAG pipeline: text extraction, chunking, embeddings, vector search, answer generation
- OCR for scanned pages and images inside PDFs (Tesseract)
- Search across all documents or only the ones you select
- Document manager that survives restarts; deleting removes it from both stores

## Stack
Java 21, Spring Boot, LangChain4j, OpenAI, Qdrant, PostgreSQL, PDFBox, Tess4J, React + Vite

## Run it
Needs Java 21, Node, Docker, an OpenAI key and Tesseract (`brew install tesseract`).

```bash
cp .env.example .env            # add your OpenAI key
docker compose up -d            # Qdrant + PostgreSQL
./create_qdrant_collection.sh   # first time only
./mvnw spring-boot:run          # backend on :8080

cd frontend && npm install && npm run dev   # frontend on :5173
```

## Run with Docker
Runs everything (Qdrant, PostgreSQL, the backend with Tesseract installed, and the frontend). Only an OpenAI key is needed.

```bash
export OPENAI_API_KEY=sk-...
docker compose --profile app up --build
```
Open http://localhost:5173. The Qdrant collection is created automatically on start.
