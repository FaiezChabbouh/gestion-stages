package tn.iit.stages.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.iit.stages.model.RoleUtilisateur;
import tn.iit.stages.model.Utilisateur;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {
    Optional<Utilisateur> findByIdentifiantIgnoreCaseAndRole(String identifiant, RoleUtilisateur role);
}
