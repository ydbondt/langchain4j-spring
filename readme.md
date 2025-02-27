# Rag structured data

## Reference docs

### LangChain4j
https://docs.langchain4j.dev/tutorials/spring-boot-integration/

### Ollama
https://hub.docker.com/r/ollama/ollama

## Getting started

Install ollama container
`docker run -d -v ollama:/root/.ollama -p 11434:11434 --name ollama ollama/ollama`

Pull the required LLM through the `ollama` container. This depends on the config in `application.properties`
 

`docker exec -it ollama ollama pull phi4` _Main LLM model. Big image! Alternatives at: https://github.com/ollama/ollama?tab=readme-ov-file#model-library_

`docker exec -it ollama ollama pull nomic-embed-text` _lightweight model specific for embedding-model_

Run the application:

`./mvnw spring-boot:run`

Visit portal on
`localhost:8080`

Example prompts for data ingestion:
```
A new uas operation was created an hour ago with name Copter1, status initiated around Brussels.
A new uas operation was yesterday with name Copter2, status Activated around Antwerp.
A new uas operation was this morning with name Copter3, status Activated around Antwerp.
```

The Stream Assistant will now have context, visit the Assistant chat to verify with a prompt like:

```
what can you tell me about uas operations
```

Will yield:
```
Certainly! Here's a summary of the UAS operations based on the information provided:

1. **Recent Operation:**
    - **Status:** Activated
    - **Creation Time:** An hour ago
    - This operation is currently active, meaning it has been fully deployed and is operational.

2. **Copter3 Operation:**
    - **Status:** Initiated
    - **Creation Time:** Yesterday
    - The operation named "Copter3" was started but hasn't yet reached full activation. It's in the preparation or preliminary phase, possibly setting up necessary parameters
```

*TODO*
- 
- Structure the output data for more consistent output https://docs.langchain4j.dev/tutorials/structured-outputs
- Ingest real data from postgres

### Interesting read:
https://tech-talk.the-experts.nl/langchain4j-rag-and-structured-outputs-513f9a7f0fb2

https://www.youtube.com/watch?v=jzuP6l54kWA
