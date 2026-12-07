package net.omaima.virementserivce.projections;

import lombok.RequiredArgsConstructor;
import net.omaima.virementserivce.entities.Virement;
import net.omaima.virementserivce.enums.EtatVirement;
import net.omaima.virementserivce.events.VirementCanceledEvent;
import net.omaima.virementserivce.events.VirementCreatedEvent;
import net.omaima.virementserivce.events.VirementExecutedEvent;
import net.omaima.virementserivce.events.VirementRejectedEvent;
import net.omaima.virementserivce.queries.GetAllVirementsQuery;
import net.omaima.virementserivce.queries.GetVirementByIdQuery;
import net.omaima.virementserivce.queries.GetVirementsByBeneficiaireQuery;
import net.omaima.virementserivce.repository.VirementRepository;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class VirementProjectionHandler {

    private final VirementRepository repository;

    @EventHandler
    public void on(VirementCreatedEvent event) {
        Virement entity = new Virement(
                event.getId(), event.getBeneficiaireId(), event.getRibCompteDebite(),
                event.getMontant(), event.getDescription(), event.getDate(),
                event.getType(), event.getEtat()
        );
        repository.save(entity);
    }

    @EventHandler
    public void on(VirementExecutedEvent event) {
        majEtat(event.getId(), EtatVirement.EXECUTED);
    }

    @EventHandler
    public void on(VirementRejectedEvent event) {
        majEtat(event.getId(), EtatVirement.REJECTED);
    }

    @EventHandler
    public void on(VirementCanceledEvent event) {
        majEtat(event.getId(), EtatVirement.CANCELED);
    }

    private void majEtat(String id, EtatVirement etat) {
        repository.findById(id).ifPresent(entity -> {
            entity.setEtat(etat);
            repository.save(entity);
        });
    }

    @QueryHandler
    public Virement handle(GetVirementByIdQuery query) {
        return repository.findById(query.getId()).orElse(null);
    }

    @QueryHandler
    public List<Virement> handle(GetAllVirementsQuery query) {
        return repository.findAll();
    }

    @QueryHandler
    public List<Virement> handle(GetVirementsByBeneficiaireQuery query) {
        return repository.findByBeneficiaireId(query.getBeneficiaireId());
    }
}
