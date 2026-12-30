package tn.iit.stages.service;

import java.util.List;
import java.util.Optional;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.stages.model.Stage;
import tn.iit.stages.repository.EnseignantRepository;
import tn.iit.stages.repository.EntrepriseRepository;
import tn.iit.stages.repository.EtudiantRepository;
import tn.iit.stages.repository.StageRepository;

@Service
@Transactional
@RequiredArgsConstructor
public class StageService {
    private final StageRepository stages;
    private final EtudiantRepository etudiants;
    private final EnseignantRepository enseignants;
    private final EntrepriseRepository entreprises;

    public List<Stage> stages() {
        return stages.findAll();
    }

    public List<Stage> stagesEnseignant(Long id) {
        return stages.findByEnseignantId(id);
    }

    public Optional<Stage> stageEtudiant(Long id) {
        return stages.findByEtudiantId(id);
    }

    public Stage stage(Long id) {
        return stages.findById(id).orElseThrow();
    }

    public void affecter(Long etudiantId, Long enseignantId, Long entrepriseId, String sujet) {
        Stage stage = stages.findByEtudiantId(etudiantId).orElseGet(Stage::new);
        stage.setEtudiant(etudiants.findById(etudiantId).orElseThrow());
        stage.setEnseignant(enseignants.findById(enseignantId).orElseThrow());
        stage.setEntreprise(entreprises.findById(entrepriseId).orElseThrow());
        stage.setSujet(sujet);
        stages.save(stage);
    }

    public long avancementMoyen() {
        return Math.round(stages.findAll().stream()
                .mapToInt(Stage::getAvancement)
                .average()
                .orElse(0));
    }

    public long stagesTermines() {
        return stages.findAll().stream()
                .filter(stage -> stage.getAvancement() == 100)
                .count();
    }
}
