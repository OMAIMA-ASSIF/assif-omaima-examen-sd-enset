package net.omaima.beneficiareservice.events;

import lombok.Value;

@Value
public class BeneficiaireUpdatedEvent {
    String id;
    String nom;
    String prenom;
}
