package net.omaima.beneficiareservice.commands;

import lombok.Value;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Value
public class DeleteBeneficiaireCommand {
    @TargetAggregateIdentifier
    String id;
}
