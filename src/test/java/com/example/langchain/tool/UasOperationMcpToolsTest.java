package com.example.langchain.tool;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.example.langchain.services.integration.UasOperation;
import com.example.langchain.services.integration.UasOperationRepository;
import java.lang.reflect.Method;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.ai.tool.annotation.Tool;

class UasOperationMcpToolsTest {

    @Test
    void findOperationByNameReturnsOperationDetailsAsJson() {
        UasOperationRepository repository = mock(UasOperationRepository.class);
        UasOperation operation = new UasOperation();
        operation.setId(42L);
        operation.setName("Test Operation");
        when(repository.findByNameContainsIgnoreCase("test")).thenReturn(Optional.of(operation));

        UasOperationMcpTools tools = new UasOperationMcpTools(repository);

        String result = tools.findOperationByName("test");

        assertThat(result).contains("\"id\":42").contains("\"name\":\"Test Operation\"");
    }

    @Test
    void findOperationByNameReturnsFallbackMessageWhenNothingMatches() {
        UasOperationRepository repository = mock(UasOperationRepository.class);
        when(repository.findByNameContainsIgnoreCase("missing")).thenReturn(Optional.empty());

        UasOperationMcpTools tools = new UasOperationMcpTools(repository);

        assertThat(tools.findOperationByName("missing")).isEqualTo("No operation found for name");
    }

    @Test
    void findOperationByNameIsExposedAsSpringAiTool() throws NoSuchMethodException {
        Method method = UasOperationMcpTools.class.getDeclaredMethod("findOperationByName", String.class);

        Tool tool = method.getAnnotation(Tool.class);

        assertThat(tool).isNotNull();
        assertThat(tool.description()).isEqualTo("Find a UAS operation by name and return its details as JSON");
    }
}
