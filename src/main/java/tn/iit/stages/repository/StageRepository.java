package tn.iit.stages.repository;
import org.springframework.data.jpa.repository.JpaRepository; import tn.iit.stages.model.Stage;
public interface StageRepository extends JpaRepository<Stage, Long> { java.util.List<Stage> findByEnseignantId(Long id); java.util.Optional<Stage> findByEtudiantId(Long id); }
