package net.omaima.virementserivce.events;

import lombok.Value;
import net.omaima.virementserivce.enums.EtatVirement;
import net.omaima.virementserivce.enums.TypeVirement;

import java.time.LocalDateTime;

@Value
public class VirementCreatedEvent {
    String id;
    String beneficiaireId;
    String ribCompteDebite;
    double montant;
    String description;
    LocalDateTime date;
    TypeVirement type;
    EtatVirement etat;
}
