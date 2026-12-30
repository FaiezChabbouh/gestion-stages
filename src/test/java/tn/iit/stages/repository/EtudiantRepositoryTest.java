package tn.iit.stages.repository;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import tn.iit.stages.model.Etudiant;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
class EtudiantRepositoryTest {
    @Autowired
    private EtudiantRepository repository;

    @Test
    void sauvegardeEtTrouveUnEtudiant() {
        Etudiant etudiant = new Etudiant();
        etudiant.setNom("Etudiant Test");
        etudiant.setEmail("test@example.com");

        Etudiant sauvegarde = repository.save(etudiant);

        assertThat(sauvegarde.getId()).isNotNull();
        assertThat(repository.findByEmailIgnoreCase("TEST@EXAMPLE.COM"))
                .isPresent();
    }
}
