### Setup Instructions

1. **Install and run Ollama**
   - Download and install Ollama from its official website.
   - Start Ollama. By default, it runs on port **11434**.

2. **Start the pgvector database**
   Run the following Docker command to start a PostgreSQL database with the pgvector extension enabled:

   ```bash
   docker run -d \
     --name pgvector-db \
     -e POSTGRES_DB=mydatabase \
     -e POSTGRES_USER=myuser \
     -e POSTGRES_PASSWORD=secret \
     -p 5432:5432 \
     pgvector/pgvector:pg16
   ```

3. **Add your PDF files**
   - Place your PDF file in:

   ```text
   src/main/resources/pdf
   ```

4. **Retrieve relevant document chunks**
   - Use the post endpoint with question in request body:

   ```text
   /api/getRelevantChunks
   ```

   - This endpoint returns the most relevant chunks from the vector database based on the user's query.

5. **Generate answers using Ollama**
   - Use the post endpoint with question in request body:

   ```text
   /api/chat
   ```

   - This endpoint retrieves relevant context from the vector database and generates an answer using the configured Ollama model.

### Configuration

You can change the embedding model and chat model in the `application.properties` file if needed.

---
