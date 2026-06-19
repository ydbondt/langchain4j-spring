# MCP Server Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Expose the `findOperationByName` tool via the MCP protocol over SSE so any MCP-compatible agent can connect and query UAS operations.

**Architecture:** Add `spring-ai-starter-mcp-server-webmvc` (Spring AI 1.0.0) to the project. Create a new `UasOperationMcpTools` Spring component that uses `@McpTool` to declare the tool. Spring AI auto-configuration picks up the bean and registers it with the MCP server endpoints (`GET /sse`, `POST /mcp/message`). No changes to existing LangChain4j code.

**Tech Stack:** Spring AI 1.0.0 (`spring-ai-starter-mcp-server-webmvc`), `@McpTool` annotation, existing `UasOperationRepository` (Spring Data JPA), Gson (already on classpath via LangChain4j).

---

## File Map

| Action | File | Responsibility |
|--------|------|----------------|
| Modify | `pom.xml` | Add Spring AI BOM + MCP server webmvc starter |
| Create | `src/main/java/com/example/langchain/tool/UasOperationMcpTools.java` | Spring `@Component` exposing `findOperationByName` as `@McpTool` |
| Modify | `src/main/resources/application.properties` | Add MCP server name/version/type config |

---

## Task 1: Add Spring AI MCP dependency

**Files:**
- Modify: `pom.xml`

- [ ] **Step 1: Add the Spring AI BOM to `dependencyManagement` in `pom.xml`**

Open `pom.xml`. In the `<dependencyManagement><dependencies>` block, add after the existing `langchain4j-bom` import:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-bom</artifactId>
    <version>1.0.0</version>
    <type>pom</type>
    <scope>import</scope>
</dependency>
```

- [ ] **Step 2: Add the MCP server webmvc starter to `<dependencies>`**

In the `<dependencies>` block, add:

```xml
<!-- Spring AI MCP Server (WebMVC / SSE) -->
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-mcp-server-webmvc</artifactId>
</dependency>
```

**Why webmvc and not webflux?** The project uses `spring-boot-starter-web` (DispatcherServlet). When both servlet and reactive are on the classpath, Spring Boot prioritises the servlet stack, so the webmvc starter must be used.

- [ ] **Step 3: Verify the dependency resolves**

```bash
./mvnw dependency:resolve -q 2>&1 | grep -E "ERROR|spring-ai-starter-mcp" | head -20
```

Expected: line `org.springframework.ai:spring-ai-starter-mcp-server-webmvc:jar:1.0.0:compile` with no errors.

If you see version-conflict errors between Spring Boot 3.3.1 and Spring AI 1.0.0, upgrade Spring Boot in `pom.xml`:

```xml
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>3.4.5</version>
    <relativePath/>
</parent>
```

Then re-run Step 3.

- [ ] **Step 4: Commit**

```bash
git add pom.xml
git commit -m "build: add spring-ai-starter-mcp-server-webmvc dependency

Co-authored-by: Copilot <223556219+Copilot@users.noreply.github.com>"
```

---

## Task 2: Create `UasOperationMcpTools`

**Files:**
- Create: `src/main/java/com/example/langchain/tool/UasOperationMcpTools.java`

- [ ] **Step 1: Create the class**

```java
package com.example.langchain.tool;

import com.example.langchain.services.integration.UasOperation;
import com.example.langchain.services.integration.UasOperationRepository;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Slf4j
@Component
public class UasOperationMcpTools {

    private final UasOperationRepository uasOperationRepository;
    private final Gson gson = new GsonBuilder().create();

    public UasOperationMcpTools(UasOperationRepository uasOperationRepository) {
        this.uasOperationRepository = uasOperationRepository;
    }

    @McpTool(description = "Find a UAS operation by name and return its details as JSON")
    public String findOperationByName(String name) {
        Optional<UasOperation> operation = uasOperationRepository.findByNameContainsIgnoreCase(name);
        if (operation.isPresent()) {
            String json = gson.toJson(operation.get());
            log.info("MCP: found operation with name {} -> {}", name, json);
            return json;
        }
        log.warn("MCP: no operation found for name {}", name);
        return "No operation found for name";
    }
}
```

**Note on Gson import:** `DbUasOperationTools` uses `com.nimbusds.jose.shaded.gson.Gson` (a shaded/bundled Gson). Use the direct `com.google.gson.Gson` import here instead since Gson is on the classpath via LangChain4j's transitive dependencies. If the build fails with a missing `com.google.gson` import, fall back to `com.nimbusds.jose.shaded.gson.Gson` and `com.nimbusds.jose.shaded.gson.GsonBuilder` (matching the import in `DbUasOperationTools`).

- [ ] **Step 2: Verify it compiles**

```bash
./mvnw compile -q 2>&1 | tail -20
```

Expected: no output (silent success). If `@McpTool` is not found, the import path may differ — check with:

```bash
./mvnw dependency:unpack -Dartifact=org.springframework.ai:spring-ai-mcp-annotations:1.0.0:jar -DoutputDirectory=/tmp/mcp-ann 2>/dev/null; find /tmp/mcp-ann -name "*.class" | grep -i "McpTool" | head -5
```

The full class name tells you the correct import package.

- [ ] **Step 3: Commit**

```bash
git add src/main/java/com/example/langchain/tool/UasOperationMcpTools.java
git commit -m "feat: add UasOperationMcpTools MCP server component

Co-authored-by: Copilot <223556219+Copilot@users.noreply.github.com>"
```

---

## Task 3: Configure MCP server properties

**Files:**
- Modify: `src/main/resources/application.properties`

- [ ] **Step 1: Add MCP server configuration**

Append to `src/main/resources/application.properties`:

```properties
# MCP Server
spring.ai.mcp.server.name=unifly-mcp
spring.ai.mcp.server.version=1.0.0
spring.ai.mcp.server.type=SYNC
```

`SYNC` matches our synchronous `findOperationByName` method. The SSE endpoints (`GET /sse`, `POST /mcp/message`) are registered automatically by the starter.

- [ ] **Step 2: Commit**

```bash
git add src/main/resources/application.properties
git commit -m "config: add MCP server properties

Co-authored-by: Copilot <223556219+Copilot@users.noreply.github.com>"
```

---

## Task 4: Verify end-to-end

- [ ] **Step 1: Start the application**

```bash
./mvnw spring-boot:run 2>&1 | grep -E "Started|MCP|mcp|ERROR|WARN" | head -30
```

Expected: `Started LangchainApplication` and no errors. You should also see Spring AI logging MCP server registration.

- [ ] **Step 2: Verify the SSE endpoint responds**

```bash
curl -N -H "Accept: text/event-stream" "http://localhost:8080/sse" &
sleep 2
```

Expected: SSE event with `event: endpoint` and a `data:` line containing the POST endpoint URL (e.g. `/mcp/message?sessionId=...`).

- [ ] **Step 3: List available tools via MCP**

Capture the `sessionId` from the SSE response in Step 2, then:

```bash
SESSION_URL=$(curl -s -N -H "Accept: text/event-stream" "http://localhost:8080/sse" 2>/dev/null | grep "^data:" | head -1 | sed 's/data: //')
# SESSION_URL will be something like /mcp/message?sessionId=abc123

curl -s -X POST "http://localhost:8080${SESSION_URL}" \
  -H "Content-Type: application/json" \
  -d '{"jsonrpc":"2.0","id":1,"method":"tools/list","params":{}}'
```

Expected: JSON response containing `"name":"findOperationByName"` in the tools array.

- [ ] **Step 4: Call the tool**

```bash
curl -s -X POST "http://localhost:8080${SESSION_URL}" \
  -H "Content-Type: application/json" \
  -d '{"jsonrpc":"2.0","id":2,"method":"tools/call","params":{"name":"findOperationByName","arguments":{"name":"test"}}}'
```

Expected: JSON response with either operation JSON or `"No operation found for name"`.
