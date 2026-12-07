package net.omaima.virementserivce.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.omaima.virementserivce.enums.EtatVirement;
import net.omaima.virementserivce.enums.TypeVirement;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor

public class Virement {
    @Id
    private String id;
    private String beneficiaireId;
    private String ribCompteDebite;
    private double montant;
    private String description;
    private LocalDateTime date;
    private TypeVirement type;
    private EtatVirement etat;
}
