package tn.iit.stages.repository;
import org.springframework.data.jpa.repository.JpaRepository; import tn.iit.stages.model.Entreprise;
public interface EntrepriseRepository extends JpaRepository<Entreprise, Long> {
  java.util.Optional<Entreprise> findByEmailIgnoreCase(String email);
}
