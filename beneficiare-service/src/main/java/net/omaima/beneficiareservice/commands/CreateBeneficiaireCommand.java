package net.omaima.beneficiareservice.commands;

import lombok.Value;
import net.omaima.beneficiareservice.enums.TypePersonne;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Value
public class CreateBeneficiaireCommand {
    @TargetAggregateIdentifier
    String id;
    String nom;
    String prenom;
    String rib;
    TypePersonne typePersonne;
}