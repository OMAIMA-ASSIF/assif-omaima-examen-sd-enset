package net.omaima.virementserivce.mcp;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import net.omaima.virementserivce.entities.Virement;
import net.omaima.virementserivce.repository.VirementRepository;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class VirementMcpController {

    private final VirementRepository repository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @PostMapping("/mcp")
    public McpMessages.McpResponse handle(@RequestBody McpMessages.McpRequest request) {
        try {
            return switch (request.getMethod()) {
                case "tools/list" -> new McpMessages.McpResponse("2.0", request.getId(), listTools(), null);
                case "tools/call" -> new McpMessages.McpResponse("2.0", request.getId(), callTool(request.getParams()), null);
                default -> new McpMessages.McpResponse("2.0", request.getId(), null,
                        new McpMessages.McpError(-32601, "Méthode inconnue : " + request.getMethod()));
            };
        } catch (Exception e) {
            return new McpMessages.McpResponse("2.0", request.getId(), null,
                    new McpMessages.McpError(-32000, e.getMessage()));
        }
    }

    private McpMessages.ToolsListResult listTools() {
        var listTool = new McpMessages.ToolDefinition(
                "list_virements", "Liste tous les virements enregistrés",
                Map.of("type", "object", "properties", Map.of()));
        var getTool = new McpMessages.ToolDefinition(
                "get_virement", "Récupère un virement à partir de son identifiant",
                Map.of("type", "object", "properties", Map.of("id", Map.of("type", "string"))));
        var byBenef = new McpMessages.ToolDefinition(
                "list_virements_beneficiaire", "Liste les virements d'un bénéficiaire donné",
                Map.of("type", "object", "properties", Map.of("beneficiaireId", Map.of("type", "string"))));
        return new McpMessages.ToolsListResult(List.of(listTool, getTool, byBenef));
    }

    @SuppressWarnings("unchecked")
    private McpMessages.ToolCallResult callTool(Map<String, Object> params) throws Exception {
        String toolName = (String) params.get("name");
        Map<String, Object> args = (Map<String, Object>) params.getOrDefault("arguments", Map.of());

        String text = switch (toolName) {
            case "list_virements" -> objectMapper.writeValueAsString(repository.findAll());
            case "get_virement" -> {
                Virement e = repository.findById((String) args.get("id")).orElse(null);
                yield e == null ? "Aucun virement trouvé" : objectMapper.writeValueAsString(e);
            }
            case "list_virements_beneficiaire" ->
                    objectMapper.writeValueAsString(repository.findByBeneficiaireId((String) args.get("beneficiaireId")));
            default -> throw new IllegalArgumentException("Outil MCP inconnu : " + toolName);
        };

        return new McpMessages.ToolCallResult(List.of(new McpMessages.ContentItem("text", text)));
    }
}
