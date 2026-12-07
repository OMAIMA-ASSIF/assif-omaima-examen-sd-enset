package net.omaima.beneficiareservice.mcp;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import net.omaima.beneficiareservice.entities.Beneficiaire;
import net.omaima.beneficiareservice.repository.BeneficiaireRepository;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;


@RestController
@RequiredArgsConstructor
public class BeneficiaireMcpController {

    private final BeneficiaireRepository repository;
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
                "list_beneficiaires",
                "Liste tous les bénéficiaires enregistrés",
                Map.of("type", "object", "properties", Map.of())
        );
        var getTool = new McpMessages.ToolDefinition(
                "get_beneficiaire",
                "Récupère un bénéficiaire à partir de son identifiant",
                Map.of("type", "object", "properties", Map.of("id", Map.of("type", "string")))
        );
        return new McpMessages.ToolsListResult(List.of(listTool, getTool));
    }

    @SuppressWarnings("unchecked")
    private McpMessages.ToolCallResult callTool(Map<String, Object> params) throws Exception {
        String toolName = (String) params.get("name");
        Map<String, Object> args = (Map<String, Object>) params.getOrDefault("arguments", Map.of());

        String text = switch (toolName) {
            case "list_beneficiaires" -> {
                List<Beneficiaire> all = repository.findAll();
                yield objectMapper.writeValueAsString(all);
            }
            case "get_beneficiaire" -> {
                String id = (String) args.get("id");
                Beneficiaire entity = repository.findById(id).orElse(null);
                yield entity == null ? "Aucun bénéficiaire trouvé pour l'id " + id
                        : objectMapper.writeValueAsString(entity);
            }
            default -> throw new IllegalArgumentException("Outil MCP inconnu : " + toolName);
        };

        return new McpMessages.ToolCallResult(List.of(new McpMessages.ContentItem("text", text)));
    }
}
