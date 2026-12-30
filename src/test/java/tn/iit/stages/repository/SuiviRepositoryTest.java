package tn.iit.stages.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import tn.iit.stages.model.Enseignant;
import tn.iit.stages.model.Entreprise;
import tn.iit.stages.model.Etudiant;
import tn.iit.stages.model.Stage;
import tn.iit.stages.model.Suivi;
import tn.iit.stages.model.TypeSuivi;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
class SuiviRepositoryTest {
    @Autowired
    private EtudiantRepository etudiants;
    @Autowired
    private EnseignantRepository enseignants;
    @Autowired
    private EntrepriseRepository entreprises;
    @Autowired
    private StageRepository stages;
    @Autowired
    private SuiviRepository suivis;

    @Test
    void sauvegardeUnSuiviLieAuStage() {
        Etudiant etudiant = new Etudiant();
        etudiant.setNom("Etudiant");
        etudiant.setEmail("etudiant.suivi@example.com");
        etudiant = etudiants.save(etudiant);

        Enseignant enseignant = new Enseignant();
        enseignant.setNom("Enseignant");
        enseignant.setEmail("enseignant.suivi@example.com");
        enseignant = enseignants.save(enseignant);

        Entreprise entreprise = new Entreprise();
        entreprise.setNom("Entreprise");
        entreprise.setEmail("entreprise.suivi@example.com");
        entreprise = entreprises.save(entreprise);

        Stage stage = new Stage();
        stage.setSujet("Stage suivi");
        stage.setAvancement(10);
        stage.setEtudiant(etudiant);
        stage.setEnseignant(enseignant);
        stage.setEntreprise(entreprise);
        stage = stages.save(stage);

        Suivi suivi = new Suivi();
        suivi.setStage(stage);
        suivi.setType(TypeSuivi.ETAPE);
        suivi.setDate(LocalDate.now());
        suivi.setTexte("Premiere etape");
        suivi.setValide(false);
        suivi = suivis.save(suivi);

        assertThat(suivi.getId()).isNotNull();
        assertThat(suivis.findById(suivi.getId()))
                .get()
                .extracting(Suivi::getTexte)
                .isEqualTo("Premiere etape");
    }
}
