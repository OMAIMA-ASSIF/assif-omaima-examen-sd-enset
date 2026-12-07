package net.omaima.beneficiareservice.web;

import lombok.RequiredArgsConstructor;
import net.omaima.beneficiareservice.entities.Beneficiaire;
import net.omaima.beneficiareservice.queries.GetAllBeneficiairesQuery;
import net.omaima.beneficiareservice.queries.GetBeneficiaireByIdQuery;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/beneficiaires")
@RequiredArgsConstructor
public class BeneficiaireQueryController {

    private final QueryGateway queryGateway;

    @GetMapping
    public CompletableFuture<List<Beneficiaire>> findAll() {
        return queryGateway.query(
                new GetAllBeneficiairesQuery(),
                ResponseTypes.multipleInstancesOf(Beneficiaire.class)
        );
    }

    @GetMapping("/{id}")
    public CompletableFuture<Beneficiaire> findById(@PathVariable String id) {
        return queryGateway.query(
                new GetBeneficiaireByIdQuery(id),
                ResponseTypes.instanceOf(Beneficiaire.class)
        );
    }
}
