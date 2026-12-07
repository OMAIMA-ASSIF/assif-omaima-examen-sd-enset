package net.omaima.beneficiareservice.projections;


import lombok.RequiredArgsConstructor;
import net.omaima.beneficiareservice.entities.Beneficiaire;
import net.omaima.beneficiareservice.events.BeneficiaireCreatedEvent;
import net.omaima.beneficiareservice.events.BeneficiaireDeletedEvent;
import net.omaima.beneficiareservice.events.BeneficiaireUpdatedEvent;
import net.omaima.beneficiareservice.queries.GetAllBeneficiairesQuery;
import net.omaima.beneficiareservice.queries.GetBeneficiaireByIdQuery;
import net.omaima.beneficiareservice.repository.BeneficiaireRepository;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class BeneficiaireProjectionHandler {

    private final BeneficiaireRepository repository;

    @EventHandler
    public void on(BeneficiaireCreatedEvent event) {
        Beneficiaire entity = new Beneficiaire(
                event.getId(), event.getNom(), event.getPrenom(),
                event.getRib(), event.getTypePersonne()
        );
        repository.save(entity);
    }

    @EventHandler
    public void on(BeneficiaireUpdatedEvent event) {
        repository.findById(event.getId()).ifPresent(entity -> {
            entity.setNom(event.getNom());
            entity.setPrenom(event.getPrenom());
            repository.save(entity);
        });
    }

    @EventHandler
    public void on(BeneficiaireDeletedEvent event) {
        repository.deleteById(event.getId());
    }

    @QueryHandler
    public Beneficiaire handle(GetBeneficiaireByIdQuery query) {
        return repository.findById(query.getId()).orElse(null);
    }

    @QueryHandler
    public List<Beneficiaire> handle(GetAllBeneficiairesQuery query) {
        return repository.findAll();
    }
}

