package com.example.langchain.tool;

import com.example.langchain.services.integration.UasOperation;
import com.example.langchain.services.integration.UasOperationRepository;
import com.nimbusds.jose.shaded.gson.Gson;
import com.nimbusds.jose.shaded.gson.GsonBuilder;
import dev.langchain4j.agent.tool.Tool;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DbUasOperationTools {
    private final UasOperationRepository uasOperationRepository;
    private final Gson gson = new GsonBuilder().create();

    public DbUasOperationTools(UasOperationRepository uasOperationRepository) {
        this.uasOperationRepository = uasOperationRepository;
    }

    @Tool("Create document entry for uas operation by name")
    String findOperationByName(String name) {
        Optional<UasOperation> operation = uasOperationRepository.findByNameContainsIgnoreCase(name);
        if (operation.isPresent()) {
            String json = gson.toJson(operation.get());
            log.info("Parsed json for operation with name {} {}", name, json);

            return json;
        }
        log.error("Could not find operation for name {}, skipping Document creation", name);
        return "No operation found for name";
    }
}
