package net.omaima.beneficiareservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import net.omaima.beneficiareservice.enums.TypePersonne;

@Data
public class BeneficiaireRequestDTO {
    @NotBlank(message = "Le nom est obligatoire")
    private String nom;
    private String prenom;
    @NotBlank(message = "Le RIB est obligatoire")
    private String rib;
    @NotNull(message = "Le type de personne est obligatoire")
    private TypePersonne typePersonne;
}
