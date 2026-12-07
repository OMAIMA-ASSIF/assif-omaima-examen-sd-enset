package net.omaima.virementserivce.aggregates;

import net.omaima.virementserivce.commands.CancelVirementCommand;
import net.omaima.virementserivce.commands.CreateVirementCommand;
import net.omaima.virementserivce.commands.ExecuteVirementCommand;
import net.omaima.virementserivce.commands.RejectVirementCommand;
import net.omaima.virementserivce.enums.EtatVirement;
import net.omaima.virementserivce.enums.TypeVirement;
import net.omaima.virementserivce.events.VirementCanceledEvent;
import net.omaima.virementserivce.events.VirementCreatedEvent;
import net.omaima.virementserivce.events.VirementExecutedEvent;
import net.omaima.virementserivce.events.VirementRejectedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.time.LocalDateTime;

@Aggregate
public class VirementAggregate {

    private static final double MONTANT_MINIMUM = 100.0;

    @AggregateIdentifier
    private String id;
    private String beneficiaireId;
    private String ribCompteDebite;
    private double montant;
    private EtatVirement etat;

    public VirementAggregate() {
    }

    @CommandHandler
    public VirementAggregate(CreateVirementCommand command) {
        if (command.getMontant() <= MONTANT_MINIMUM) {
            throw new IllegalArgumentException(
                    "Le montant du virement (" + command.getMontant() + " DH) doit être strictement supérieur à 100 DH");
        }
        if (!soldeSuffisant(command.getRibCompteDebite(), command.getMontant())) {
            throw new IllegalStateException(
                    "Solde insuffisant sur le compte " + command.getRibCompteDebite() + " pour ce virement");
        }

        AggregateLifecycle.apply(new VirementCreatedEvent(
                command.getId(),
                command.getBeneficiaireId(),
                command.getRibCompteDebite(),
                command.getMontant(),
                command.getDescription(),
                LocalDateTime.now(),
                command.getType() != null ? command.getType() : TypeVirement.NORMAL,
                EtatVirement.PENDING
        ));
    }

    @CommandHandler
    public void handle(ExecuteVirementCommand command) {
        verifierTransitionAutorisee(EtatVirement.EXECUTED);
        AggregateLifecycle.apply(new VirementExecutedEvent(command.getId()));
    }

    @CommandHandler
    public void handle(RejectVirementCommand command) {
        verifierTransitionAutorisee(EtatVirement.REJECTED);
        AggregateLifecycle.apply(new VirementRejectedEvent(command.getId(), command.getMotif()));
    }

    @CommandHandler
    public void handle(CancelVirementCommand command) {
        verifierTransitionAutorisee(EtatVirement.CANCELED);
        AggregateLifecycle.apply(new VirementCanceledEvent(command.getId()));
    }

    @EventSourcingHandler
    public void on(VirementCreatedEvent event) {
        this.id = event.getId();
        this.beneficiaireId = event.getBeneficiaireId();
        this.ribCompteDebite = event.getRibCompteDebite();
        this.montant = event.getMontant();
        this.etat = EtatVirement.PENDING;
    }

    @EventSourcingHandler
    public void on(VirementExecutedEvent event) {
        this.etat = EtatVirement.EXECUTED;
    }

    @EventSourcingHandler
    public void on(VirementRejectedEvent event) {
        this.etat = EtatVirement.REJECTED;
    }

    @EventSourcingHandler
    public void on(VirementCanceledEvent event) {
        this.etat = EtatVirement.CANCELED;
    }

    private void verifierTransitionAutorisee(EtatVirement etatCible) {
        if (this.etat != EtatVirement.PENDING) {
            throw new IllegalStateException(
                    "Transition non autorisée : impossible de passer de " + this.etat + " vers " + etatCible);
        }
    }

    private boolean soldeSuffisant(String ribCompteDebite, double montant) {
        double soldeSimule = 10_000.0;
        return soldeSimule >= montant;
    }
}
