package tn.iit.stages.api;

import java.util.List;
import java.util.NoSuchElementException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import tn.iit.stages.api.dto.AffectationDTO;
import tn.iit.stages.api.dto.ContactDTO;
import tn.iit.stages.api.dto.StageDTO;
import tn.iit.stages.api.dto.StatistiquesDTO;
import tn.iit.stages.model.Contact;
import tn.iit.stages.model.Stage;
import tn.iit.stages.service.GestionService;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Validated
public class StageRestController {
    private final GestionService service;

    @GetMapping("/stages")
    public List<StageDTO> liste() {
        return service.stages().stream().map(this::toDTO).toList();
    }

    @GetMapping("/stages/{id}")
    public ResponseEntity<StageDTO> detail(
            @PathVariable @Positive(message = "L'identifiant doit etre positif") Long id) {
        return ResponseEntity.ok(toDTO(service.stage(id)));
    }

    @GetMapping("/enseignants/{id}/stages")
    public List<StageDTO> stagesEnseignant(
            @PathVariable @Positive(message = "L'identifiant doit etre positif") Long id) {
        return service.stagesEnseignant(id).stream().map(this::toDTO).toList();
    }

    @GetMapping("/etudiants/{id}/stage")
    public ResponseEntity<StageDTO> stageEtudiant(
            @PathVariable @Positive(message = "L'identifiant doit etre positif") Long id) {
        return service.stageEtudiant(id)
                .map(this::toDTO)
                .map(ResponseEntity::ok)
                .orElseThrow(NoSuchElementException::new);
    }

    @PostMapping("/stages")
    public ResponseEntity<Void> affecter(@Valid @RequestBody AffectationDTO affectation) {
        service.affecter(
                affectation.etudiant(),
                affectation.enseignant(),
                affectation.entreprise(),
                affectation.sujet()
        );
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/statistiques")
    public StatistiquesDTO statistiques() {
        List<Stage> stages = service.stages();
        return new StatistiquesDTO(
                stages.size(),
                service.avancementMoyen(),
                service.stagesTermines()
        );
    }

    private StageDTO toDTO(Stage stage) {
        return new StageDTO(
                stage.getId(),
                stage.getSujet(),
                stage.getAvancement(),
                toDTO(stage.getEtudiant()),
                toDTO(stage.getEnseignant()),
                toDTO(stage.getEntreprise())
        );
    }

    private ContactDTO toDTO(Contact contact) {
        return new ContactDTO(contact.getId(), contact.getNom(), contact.getEmail());
    }
}
