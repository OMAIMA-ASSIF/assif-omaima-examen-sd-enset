package net.omaima.virementserivce.web;

import lombok.RequiredArgsConstructor;
import net.omaima.virementserivce.entities.Virement;
import net.omaima.virementserivce.queries.GetAllVirementsQuery;
import net.omaima.virementserivce.queries.GetVirementByIdQuery;
import net.omaima.virementserivce.queries.GetVirementsByBeneficiaireQuery;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/virements")
@RequiredArgsConstructor
public class VirementQueryController {

    private final QueryGateway queryGateway;

    @GetMapping
    public CompletableFuture<List<Virement>> findAll() {
        return queryGateway.query(new GetAllVirementsQuery(), ResponseTypes.multipleInstancesOf(Virement.class));
    }

    @GetMapping("/{id}")
    public CompletableFuture<Virement> findById(@PathVariable String id) {
        return queryGateway.query(new GetVirementByIdQuery(id), ResponseTypes.instanceOf(Virement.class));
    }

    @GetMapping("/beneficiaire/{beneficiaireId}")
    public CompletableFuture<List<Virement>> findByBeneficiaire(@PathVariable String beneficiaireId) {
        return queryGateway.query(
                new GetVirementsByBeneficiaireQuery(beneficiaireId),
                ResponseTypes.multipleInstancesOf(Virement.class)
        );
    }
}
