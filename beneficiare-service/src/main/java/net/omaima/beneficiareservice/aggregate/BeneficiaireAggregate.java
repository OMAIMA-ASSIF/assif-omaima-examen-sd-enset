package net.omaima.beneficiareservice.aggregate;

import net.omaima.beneficiareservice.commands.CreateBeneficiaireCommand;
import net.omaima.beneficiareservice.commands.DeleteBeneficiaireCommand;
import net.omaima.beneficiareservice.commands.UpdateBeneficiaireCommand;
import net.omaima.beneficiareservice.enums.TypePersonne;
import net.omaima.beneficiareservice.events.BeneficiaireCreatedEvent;
import net.omaima.beneficiareservice.events.BeneficiaireDeletedEvent;
import net.omaima.beneficiareservice.events.BeneficiaireUpdatedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
public class BeneficiaireAggregate {

    @AggregateIdentifier
    private String id;
    private String nom;
    private String prenom;
    private String rib;
    private TypePersonne typePersonne;
    private boolean supprime = false;

    public BeneficiaireAggregate() {
    }

    @CommandHandler
    public BeneficiaireAggregate(CreateBeneficiaireCommand command) {
        // Règle métier : un RIB doit être valide avant création du bénéficiaire
        if (!isRibValide(command.getRib())) {
            throw new IllegalArgumentException("RIB invalide : " + command.getRib());
        }
        if (command.getNom() == null || command.getNom().isBlank()) {
            throw new IllegalArgumentException("Le nom du bénéficiaire est obligatoire");
        }

        AggregateLifecycle.apply(new BeneficiaireCreatedEvent(
                command.getId(),
                command.getNom(),
                command.getPrenom(),
                command.getRib(),
                command.getTypePersonne()
        ));
    }

    @CommandHandler
    public void handle(UpdateBeneficiaireCommand command) {
        if (supprime) {
            throw new IllegalStateException("Impossible de modifier un bénéficiaire supprimé");
        }
        AggregateLifecycle.apply(new BeneficiaireUpdatedEvent(
                command.getId(), command.getNom(), command.getPrenom()
        ));
    }

    @CommandHandler
    public void handle(DeleteBeneficiaireCommand command) {
        if (supprime) {
            return;
        }
        AggregateLifecycle.apply(new BeneficiaireDeletedEvent(command.getId()));
    }

    @EventSourcingHandler
    public void on(BeneficiaireCreatedEvent event) {
        this.id = event.getId();
        this.nom = event.getNom();
        this.prenom = event.getPrenom();
        this.rib = event.getRib();
        this.typePersonne = event.getTypePersonne();
    }

    @EventSourcingHandler
    public void on(BeneficiaireUpdatedEvent event) {
        this.nom = event.getNom();
        this.prenom = event.getPrenom();
    }

    @EventSourcingHandler
    public void on(BeneficiaireDeletedEvent event) {
        this.supprime = true;
    }

    /**
     * Pour le POC : simule l'appel à un service REST externe de validation de RIB
     * (ex. service bancaire central). Règle simplifiée : un RIB marocain valide
     * comporte exactement 24 caractères alphanumériques.
     */
    private boolean isRibValide(String rib) {
        if (rib == null) {
            return false;
        }
        String ribNettoye = rib.trim();
        return ribNettoye.length() == 24 && ribNettoye.matches("^[A-Za-z0-9]+$");
    }
}