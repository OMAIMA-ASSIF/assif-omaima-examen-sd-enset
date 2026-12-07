package net.omaima.chatbotservice.mcp;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;


@Component
@Slf4j
public class McpClient {

    private final WebClient.Builder webClientBuilder;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public McpClient(WebClient.Builder webClientBuilder) {
        this.webClientBuilder = webClientBuilder;
    }
    public String callTool(String serviceName, String toolName, Map<String, Object> arguments) {
        ObjectNode params = objectMapper.createObjectNode();
        params.put("name", toolName);
        params.set("arguments", objectMapper.valueToTree(arguments));

        ObjectNode request = objectMapper.createObjectNode();
        request.put("jsonrpc", "2.0");
        request.put("id", 1);
        request.put("method", "tools/call");
        request.set("params", params);

        try {
            JsonNode response = webClientBuilder.build()
                    .post()
                    .uri("http://" + serviceName + "/mcp")
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .block();

            if (response == null) {
                return "Aucune réponse du service " + serviceName;
            }
            if (response.has("error")) {
                return "Erreur MCP (" + serviceName + ") : " + response.get("error").get("message").asText();
            }
            JsonNode content = response.path("result").path("content");
            if (content.isArray() && content.size() > 0) {
                return content.get(0).path("text").asText();
            }
            return response.toString();
        } catch (Exception e) {
            log.error("Erreur lors de l'appel MCP vers {} ({})", serviceName, toolName, e);
            return "Le service " + serviceName + " est momentanément indisponible.";
        }
    }
}
