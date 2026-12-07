package net.omaima.beneficiareservice.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import net.omaima.beneficiareservice.commands.CreateBeneficiaireCommand;
import net.omaima.beneficiareservice.commands.DeleteBeneficiaireCommand;
import net.omaima.beneficiareservice.commands.UpdateBeneficiaireCommand;
import net.omaima.beneficiareservice.dto.BeneficiaireRequestDTO;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/beneficiaires")
@RequiredArgsConstructor
public class BeneficiaireCommandController {

    private final CommandGateway commandGateway;

    @PostMapping
    public CompletableFuture<ResponseEntity<String>> create(@Valid @RequestBody BeneficiaireRequestDTO dto) {
        String id = UUID.randomUUID().toString();
        CreateBeneficiaireCommand command = new CreateBeneficiaireCommand(
                id, dto.getNom(), dto.getPrenom(), dto.getRib(), dto.getTypePersonne()
        );
        return commandGateway.send(command)
                .thenApply(result -> ResponseEntity.ok(id));
    }

    @PutMapping("/{id}")
    public CompletableFuture<ResponseEntity<Void>> update(@PathVariable String id,
                                                            @RequestBody BeneficiaireRequestDTO dto) {
        UpdateBeneficiaireCommand command = new UpdateBeneficiaireCommand(id, dto.getNom(), dto.getPrenom());
        return commandGateway.send(command).thenApply(r -> ResponseEntity.ok().build());
    }

    @DeleteMapping("/{id}")
    public CompletableFuture<ResponseEntity<Void>> delete(@PathVariable String id) {
        return commandGateway.send(new DeleteBeneficiaireCommand(id))
                .thenApply(r -> ResponseEntity.ok().build());
    }
}
