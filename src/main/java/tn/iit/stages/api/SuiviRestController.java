package tn.iit.stages.api;

import java.util.List;
import java.util.Set;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import tn.iit.stages.api.dto.AjoutSuiviDTO;
import tn.iit.stages.api.dto.SuiviDTO;
import tn.iit.stages.model.Stage;
import tn.iit.stages.model.Suivi;
import tn.iit.stages.model.TypeSuivi;
import tn.iit.stages.service.GestionService;

@RestController
@RequestMapping("/api/stages/{stageId}/suivis")
@RequiredArgsConstructor
@Validated
public class SuiviRestController {
    private final GestionService service;

    private static final Set<TypeSuivi> DROITS_ENSEIGNANT = Set.of(
            TypeSuivi.REUNION,
            TypeSuivi.OBSERVATION,
            TypeSuivi.RECOMMANDATION,
            TypeSuivi.ETAPE
    );

    private static final Set<TypeSuivi> DROITS_ETUDIANT = Set.of(
            TypeSuivi.AVANCEMENT,
            TypeSuivi.LIVRABLE
    );

    @GetMapping
    public ResponseEntity<List<SuiviDTO>> liste(
            @PathVariable @Positive(message = "L'identifiant du stage doit etre positif") Long stageId) {
        Stage stage = service.stage(stageId);
        List<SuiviDTO> suivis = stage.getSuivis().stream().map(this::toDTO).toList();
        return ResponseEntity.ok(suivis);
    }

    @PostMapping
    public ResponseEntity<Void> ajouter(
            @PathVariable @Positive(message = "L'identifiant du stage doit etre positif") Long stageId,
            @RequestParam String role,
            @Valid @RequestBody AjoutSuiviDTO suivi) {
        verifierRole(role);
        verifierDroit(role, suivi.type());

        service.ajouterSuivi(
                stageId,
                suivi.type(),
                suivi.date(),
                suivi.texte(),
                suivi.avancement()
        );
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PutMapping("/{id}/validation")
    public ResponseEntity<Void> valider(
            @PathVariable @Positive(message = "L'identifiant du stage doit etre positif") Long stageId,
            @PathVariable @Positive(message = "L'identifiant du suivi doit etre positif") Long id,
            @RequestParam String role) {
        if (!"enseignant".equals(role)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Seul l'enseignant peut valider une etape");
        }

        Stage stage = service.stage(stageId);
        Suivi suivi = stage.getSuivis().stream()
                .filter(x -> x.getId().equals(id))
                .findFirst()
                .orElseThrow();
        if (suivi.getType() != TypeSuivi.ETAPE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Seules les etapes peuvent etre validees");
        }
        service.valider(stageId, id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(
            @PathVariable @Positive(message = "L'identifiant du stage doit etre positif") Long stageId,
            @PathVariable @Positive(message = "L'identifiant du suivi doit etre positif") Long id,
            @RequestParam String role) {
        if (!"enseignant".equals(role)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Seul l'enseignant peut supprimer un suivi");
        }

        service.stage(stageId);
        service.retirer(stageId, id);
        return ResponseEntity.noContent().build();
    }

    private void verifierRole(String role) {
        if (!"enseignant".equals(role) && !"etudiant".equals(role)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Le role doit etre enseignant ou etudiant");
        }
    }

    private void verifierDroit(String role, TypeSuivi type) {
        boolean autorise = "enseignant".equals(role)
                ? DROITS_ENSEIGNANT.contains(type)
                : DROITS_ETUDIANT.contains(type);
        if (!autorise) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Ce type de suivi n'est pas autorise pour ce role");
        }
    }

    private SuiviDTO toDTO(Suivi suivi) {
        return new SuiviDTO(
                suivi.getId(),
                suivi.getType(),
                suivi.getDate(),
                suivi.getTexte(),
                suivi.isValide()
        );
    }
}
