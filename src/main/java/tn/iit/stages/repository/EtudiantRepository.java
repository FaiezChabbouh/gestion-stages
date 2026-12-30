package tn.iit.stages.repository;
import org.springframework.data.jpa.repository.JpaRepository; import tn.iit.stages.model.Etudiant;
public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {
  java.util.Optional<Etudiant> findByEmailIgnoreCase(String email);
}
