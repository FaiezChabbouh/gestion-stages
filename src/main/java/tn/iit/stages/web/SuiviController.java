package tn.iit.stages.web;
import java.time.LocalDate; import java.util.*; import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat; import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller; import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*; import org.springframework.web.server.ResponseStatusException;
import tn.iit.stages.model.TypeSuivi; import tn.iit.stages.service.GestionService;
import static tn.iit.stages.model.TypeSuivi.*;
/** Pages enseignant et étudiant. */
@Controller @RequiredArgsConstructor
public class SuiviController {
  private final GestionService service;
  private static final Map<String, List<TypeSuivi>> DROITS = Map.of(
    "enseignant", List.of(REUNION, OBSERVATION, RECOMMANDATION, ETAPE),
    "etudiant", List.of(AVANCEMENT, LIVRABLE));

  @GetMapping("/") String accueil(Model m) {
    m.addAttribute("enseignants", service.contacts("enseignants"));
    m.addAttribute("etudiants", service.contacts("etudiants"));
    return "index";
  }
  @GetMapping("/enseignants/{id}") String enseignant(@PathVariable Long id, Model m) {
    m.addAttribute("stages", service.stagesEnseignant(id));
    return "enseignant";
  }
  @GetMapping("/etudiants/{id}") String etudiant(@PathVariable Long id) {
    return service.stageEtudiant(id).map(s -> "redirect:/etudiant/stages/" + s.getId()).orElse("redirect:/?sansStage");
  }
  @GetMapping("/{role:enseignant|etudiant}/stages/{id}") String stage(@PathVariable String role, @PathVariable Long id, Model m) {
    m.addAttribute("s", service.stage(id));
    m.addAttribute("role", role);
    m.addAttribute("types", DROITS.get(role));
    return "stage";
  }
  @PostMapping("/{role:enseignant|etudiant}/stages/{id}")
  String ajouter(@PathVariable String role, @PathVariable Long id, @RequestParam TypeSuivi type, @RequestParam String texte,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
      @RequestParam(required = false) Integer avancement) {
    if (!DROITS.get(role).contains(type) || texte.isBlank() || texte.length() > 1000) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
    service.ajouterSuivi(id, type, date, texte, avancement);
    return "redirect:/{role}/stages/{id}";
  }
  @PostMapping("/enseignant/stages/{id}/suivis/{suivi}/{action:valider|retirer}")
  String agir(@PathVariable Long id, @PathVariable Long suivi, @PathVariable String action) {
    if (action.equals("valider")) service.valider(id, suivi); else service.retirer(id, suivi);
    return "redirect:/enseignant/stages/{id}";
  }
}
