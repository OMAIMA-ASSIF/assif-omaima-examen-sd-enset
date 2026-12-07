package net.omaima.virementserivce.commands;

import lombok.Value;
import net.omaima.virementserivce.enums.TypeVirement;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Value
public class CreateVirementCommand {
    @TargetAggregateIdentifier
    String id;
    String beneficiaireId;
    String ribCompteDebite;
    double montant;
    String description;
    TypeVirement type;
}
