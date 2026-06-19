# MCP Server Design

**Date:** 2026-06-19  
**Status:** Approved

## Goal

Expose the existing `findOperationByName` tool via the Model Context Protocol (MCP) so any MCP-compatible agent can connect to this Spring Boot application and query UAS operations.

## Architecture

The Spring Boot app gains an MCP server layer alongside the existing REST/Hilla layer. Spring AI's MCP auto-configuration registers SSE and message endpoints. A new `UasOperationMcpTools` class declares the tool and delegates to the existing `UasOperationRepository`.

```
External Agent (any MCP-compatible client)
        │  HTTP SSE  (MCP protocol / JSON-RPC 2.0)
        ▼
  Spring Boot App  (port 8080)
  ├── MCP Server layer  (Spring AI)
  │     ├── GET  /sse          ← agent connects here
  │     ├── POST /mcp/message  ← agent sends tool calls here
  │     └── UasOperationMcpTools ──► UasOperationRepository ──► PostgreSQL
  └── Existing REST / Hilla layer (unchanged)
```

LangChain4j continues to handle all internal AI/chat logic untouched.

## Components

### Dependency

`spring-ai-mcp-server-spring-boot-starter` (Spring AI 1.0.x) added to `pom.xml`. This library is a Spring Boot wrapper around the official `io.modelcontextprotocol.sdk:mcp` Java SDK.

### `UasOperationMcpTools`

New Spring `@Service` in `com.example.langchain.tool`. Annotated with Spring AI's `@Tool` (distinct from LangChain4j's `@Tool`). Injects `UasOperationRepository` and delegates to it.

```java
@Tool(description = "Find a UAS operation by name")
public String findOperationByName(String name) { ... }
```

Returns the operation as JSON, or `"No operation found for name"` if not found — consistent with existing `DbUasOperationTools` behaviour.

Registered as a `ToolCallbackProvider` bean so Spring AI MCP auto-configuration picks it up.

### Configuration (`application.properties`)

```properties
spring.ai.mcp.server.name=unifly-mcp
spring.ai.mcp.server.version=1.0.0
```

### No changes to existing code

`DbUasOperationTools`, `AiServicesConfig`, `Assistant`, and all controllers remain unchanged.

## Data Flow

1. Agent connects to `GET /sse` to establish MCP session
2. Agent calls `tools/list` → server responds with `findOperationByName` descriptor
3. Agent calls `tools/call` with `name` argument via `POST /mcp/message`
4. `UasOperationMcpTools.findOperationByName` queries PostgreSQL via `UasOperationRepository`
5. Result returned as JSON string to the agent

## Error Handling

- Operation not found → returns `"No operation found for name"` (no exception)
- Repository errors propagate as MCP error responses automatically via Spring AI

## Testing

Manual verification (no automated tests exist in this project):

1. Start the app (`./mvnw spring-boot:run`)
2. Connect an MCP client to `http://localhost:8080/sse`
3. Call `findOperationByName` with a known operation name
4. Verify the JSON response contains the operation data
