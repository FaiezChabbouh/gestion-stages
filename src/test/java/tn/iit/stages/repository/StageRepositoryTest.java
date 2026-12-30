package tn.iit.stages.repository;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import tn.iit.stages.model.Enseignant;
import tn.iit.stages.model.Entreprise;
import tn.iit.stages.model.Etudiant;
import tn.iit.stages.model.Stage;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
class StageRepositoryTest {
    @Autowired
    private EtudiantRepository etudiants;
    @Autowired
    private EnseignantRepository enseignants;
    @Autowired
    private EntrepriseRepository entreprises;
    @Autowired
    private StageRepository stages;

    @Test
    void trouveLesStagesParEnseignantEtEtudiant() {
        Etudiant etudiant = new Etudiant();
        etudiant.setNom("Etudiant");
        etudiant.setEmail("etudiant.stage@example.com");
        etudiant = etudiants.save(etudiant);

        Enseignant enseignant = new Enseignant();
        enseignant.setNom("Enseignant");
        enseignant.setEmail("enseignant.stage@example.com");
        enseignant = enseignants.save(enseignant);

        Entreprise entreprise = new Entreprise();
        entreprise.setNom("Entreprise");
        entreprise.setEmail("entreprise.stage@example.com");
        entreprise = entreprises.save(entreprise);

        Stage stage = new Stage();
        stage.setSujet("Projet de test");
        stage.setAvancement(25);
        stage.setEtudiant(etudiant);
        stage.setEnseignant(enseignant);
        stage.setEntreprise(entreprise);
        stage = stages.save(stage);

        assertThat(stages.findByEnseignantId(enseignant.getId())).extracting(Stage::getId)
                .contains(stage.getId());
        assertThat(stages.findByEtudiantId(etudiant.getId()))
                .isPresent()
                .get()
                .extracting(Stage::getSujet)
                .isEqualTo("Projet de test");
    }
}
