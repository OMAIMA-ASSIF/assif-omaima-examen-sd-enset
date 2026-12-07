package net.omaima.virementserivce.events;

import lombok.Value;

@Value
public class VirementRejectedEvent {
    String id;
    String motif;
}
