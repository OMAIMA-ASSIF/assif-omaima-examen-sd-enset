package net.omaima.beneficiareservice.mcp;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

public class McpMessages {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class McpRequest {
        private String jsonrpc = "2.0";
        private Object id;
        private String method;
        private Map<String, Object> params;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class McpResponse {
        private String jsonrpc = "2.0";
        private Object id;
        private Object result;
        private McpError error;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class McpError {
        private int code;
        private String message;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ToolDefinition {
        private String name;
        private String description;
        private Map<String, Object> inputSchema;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ToolsListResult {
        private List<ToolDefinition> tools;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ContentItem {
        private String type; // "text"
        private String text;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ToolCallResult {
        private List<ContentItem> content;
    }
}
