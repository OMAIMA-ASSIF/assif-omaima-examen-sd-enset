package net.omaima.beneficiareservice.events;

import lombok.Value;
import net.omaima.beneficiareservice.enums.TypePersonne;

@Value
public class BeneficiaireCreatedEvent {
    String id;
    String nom;
    String prenom;
    String rib;
    TypePersonne typePersonne;
}