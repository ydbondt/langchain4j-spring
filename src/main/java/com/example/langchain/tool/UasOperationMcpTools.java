package com.example.langchain.tool;

import com.example.langchain.services.integration.UasOperation;
import com.example.langchain.services.integration.UasOperationRepository;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import java.time.ZonedDateTime;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class UasOperationMcpTools {

    private final UasOperationRepository uasOperationRepository;
    private final Gson gson =
            new GsonBuilder()
                    .registerTypeAdapter(
                            ZonedDateTime.class,
                            (JsonSerializer<ZonedDateTime>) (src, typeOfSrc, context) -> new JsonPrimitive(src.toString()))
                    .create();

    public UasOperationMcpTools(UasOperationRepository uasOperationRepository) {
        this.uasOperationRepository = uasOperationRepository;
    }

    @Tool(description = "Find a UAS operation by name and return its details as JSON")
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
