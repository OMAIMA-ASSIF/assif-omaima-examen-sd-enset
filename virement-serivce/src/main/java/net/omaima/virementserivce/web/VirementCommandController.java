package net.omaima.virementserivce.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import net.omaima.virementserivce.commands.CancelVirementCommand;
import net.omaima.virementserivce.commands.CreateVirementCommand;
import net.omaima.virementserivce.commands.ExecuteVirementCommand;
import net.omaima.virementserivce.commands.RejectVirementCommand;
import net.omaima.virementserivce.dto.RejectVirementRequestDTO;
import net.omaima.virementserivce.dto.VirementRequestDTO;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/virements")
@RequiredArgsConstructor
public class VirementCommandController {

    private final CommandGateway commandGateway;

    @PostMapping
    public CompletableFuture<ResponseEntity<String>> create(@Valid @RequestBody VirementRequestDTO dto) {
        String id = UUID.randomUUID().toString();
        CreateVirementCommand command = new CreateVirementCommand(
                id, dto.getBeneficiaireId(), dto.getRibCompteDebite(),
                dto.getMontant(), dto.getDescription(), dto.getType()
        );
        return commandGateway.send(command).thenApply(r -> ResponseEntity.ok(id));
    }

    @PutMapping("/{id}/executer")
    public CompletableFuture<ResponseEntity<Void>> executer(@PathVariable String id) {
        return commandGateway.send(new ExecuteVirementCommand(id)).thenApply(r -> ResponseEntity.ok().build());
    }

    @PutMapping("/{id}/rejeter")
    public CompletableFuture<ResponseEntity<Void>> rejeter(@PathVariable String id,
                                                             @RequestBody(required = false) RejectVirementRequestDTO dto) {
        String motif = dto != null ? dto.getMotif() : null;
        return commandGateway.send(new RejectVirementCommand(id, motif)).thenApply(r -> ResponseEntity.ok().build());
    }

    @PutMapping("/{id}/annuler")
    public CompletableFuture<ResponseEntity<Void>> annuler(@PathVariable String id) {
        return commandGateway.send(new CancelVirementCommand(id)).thenApply(r -> ResponseEntity.ok().build());
    }
}
