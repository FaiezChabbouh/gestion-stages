package tn.iit.stages.repository;
import org.springframework.data.jpa.repository.JpaRepository; import tn.iit.stages.model.Enseignant;
public interface EnseignantRepository extends JpaRepository<Enseignant, Long> {
  java.util.Optional<Enseignant> findByEmailIgnoreCase(String email);
}
