package net.omaima.beneficiareservice.repository;

import net.omaima.beneficiareservice.entities.Beneficiaire;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BeneficiaireRepository extends JpaRepository<Beneficiaire, String> {
}
