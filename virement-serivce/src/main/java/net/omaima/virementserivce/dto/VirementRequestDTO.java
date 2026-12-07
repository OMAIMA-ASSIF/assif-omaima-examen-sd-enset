package net.omaima.virementserivce.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import net.omaima.virementserivce.enums.TypeVirement;

@Data
public class VirementRequestDTO {
    @NotBlank(message = "L'identifiant du bénéficiaire est obligatoire")
    private String beneficiaireId;
    @NotBlank(message = "Le RIB du compte débité est obligatoire")
    private String ribCompteDebite;
    @Positive(message = "Le montant doit être positif")
    private double montant;
    private String description;
    private TypeVirement type;
}
