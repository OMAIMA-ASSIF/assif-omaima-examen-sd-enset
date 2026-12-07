package net.omaima.chatbotservice.service;

import lombok.RequiredArgsConstructor;
import net.omaima.chatbotservice.mcp.McpClient;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class ChatService {

    private static final String BENEFICIAIRE_SERVICE = "beneficiaire-service";
    private static final String VIREMENT_SERVICE = "virement-service";

    private final McpClient mcpClient;

    private static final Pattern ID_PATTERN = Pattern.compile(
            "[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}");

    public String repondre(String message) {
        if (message == null || message.isBlank()) {
            return "Posez-moi une question sur vos bénéficiaires ou vos virements 🙂";
        }
        String texte = message.toLowerCase();
        String idExtrait = extraireId(message);

        String resultatBrut;
        if (contient(texte, "virement") && idExtrait != null) {
            resultatBrut = mcpClient.callTool(VIREMENT_SERVICE, "get_virement", Map.of("id", idExtrait));
            return enrichirAvecLLM("Voici les informations sur ce virement :\n" + resultatBrut);
        }
        if (contient(texte, "virement") && contient(texte, "beneficiaire", "bénéficiaire")) {
            if (idExtrait != null) {
                resultatBrut = mcpClient.callTool(VIREMENT_SERVICE, "list_virements_beneficiaire", Map.of("beneficiaireId", idExtrait));
                return enrichirAvecLLM("Virements de ce bénéficiaire :\n" + resultatBrut);
            }
        }
        if (contient(texte, "virement")) {
            resultatBrut = mcpClient.callTool(VIREMENT_SERVICE, "list_virements", Map.of());
            return enrichirAvecLLM("Voici la liste des virements :\n" + resultatBrut);
        }
        if (contient(texte, "beneficiaire", "bénéficiaire") && idExtrait != null) {
            resultatBrut = mcpClient.callTool(BENEFICIAIRE_SERVICE, "get_beneficiaire", Map.of("id", idExtrait));
            return enrichirAvecLLM("Voici ce bénéficiaire :\n" + resultatBrut);
        }
        if (contient(texte, "beneficiaire", "bénéficiaire")) {
            resultatBrut = mcpClient.callTool(BENEFICIAIRE_SERVICE, "list_beneficiaires", Map.of());
            return enrichirAvecLLM("Voici la liste des bénéficiaires :\n" + resultatBrut);
        }

        return "Je peux vous renseigner sur vos bénéficiaires et vos virements. "
                + "Essayez par exemple : \"liste des bénéficiaires\" ou \"liste des virements\".";
    }

    private boolean contient(String texte, String... motsClefs) {
        for (String mot : motsClefs) {
            if (texte.contains(mot)) return true;
        }
        return false;
    }

    private String extraireId(String message) {
        Matcher matcher = ID_PATTERN.matcher(message);
        return matcher.find() ? matcher.group() : null;
    }

    private String enrichirAvecLLM(String contexteMcp) {
        return Objects.requireNonNullElse(contexteMcp, "Aucune donnée disponible.");
    }
}
