package net.omaima.virementserivce.commands;

import lombok.Value;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Value
public class RejectVirementCommand {
    @TargetAggregateIdentifier
    String id;
    String motif;
}
