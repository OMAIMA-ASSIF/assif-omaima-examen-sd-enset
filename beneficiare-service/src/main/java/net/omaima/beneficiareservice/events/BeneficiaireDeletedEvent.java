package net.omaima.beneficiareservice.events;

import lombok.Value;

@Value
public class BeneficiaireDeletedEvent {
    String id;
}