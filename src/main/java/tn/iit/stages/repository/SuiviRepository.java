package tn.iit.stages.repository;
import org.springframework.data.jpa.repository.JpaRepository; import tn.iit.stages.model.Suivi;
public interface SuiviRepository extends JpaRepository<Suivi, Long> {  }
