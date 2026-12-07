package net.omaima.beneficiareservice.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import net.omaima.beneficiareservice.enums.TypePersonne;

@Entity
public class Beneficiaire {
    @Id
    private String id;
    private String nom;
    private String prenom;
    private String rib;
    @Enumerated(EnumType.STRING)
    private TypePersonne typePersonne;
}
