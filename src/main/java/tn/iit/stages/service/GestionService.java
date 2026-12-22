package tn.iit.stages.service;
import java.time.LocalDate; import java.util.*; import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.model.*; import tn.iit.stages.repository.*;
@Service @Transactional @RequiredArgsConstructor
public class GestionService {
  private final EtudiantRepository etudiants;
  private final EnseignantRepository enseignants;
  private final EntrepriseRepository entreprises;
  private final StageRepository stages;
  private final SuiviRepository suivis;

  @SuppressWarnings("unchecked")
  private <T extends Contact> JpaRepository<T, Long> repo(String type) {
    return (JpaRepository<T, Long>) switch (type) {
      case "etudiants" -> etudiants; case "enseignants" -> enseignants; case "entreprises" -> entreprises;
      default -> throw new NoSuchElementException("Rubrique inconnue");
    };
  }
  public List<Contact> contacts(String type) { return new ArrayList<>(repo(type).findAll()); }
  public Contact contact(String type, Long id) { return repo(type).findById(id).orElseThrow(); }
  public void enregistrer(String type, Long id, String nom, String email) {
    Contact c = id != null ? contact(type, id) : switch (type) {
      case "etudiants" -> new Etudiant(); case "enseignants" -> new Enseignant(); default -> new Entreprise();
    };
    c.setNom(nom); c.setEmail(email); repo(type).save(c);
  }
  public void supprimer(String type, Long id) { repo(type).deleteById(id); }

  public List<Stage> stages() { return stages.findAll(); }
  public List<Stage> stagesEnseignant(Long id) { return stages.findByEnseignantId(id); }
  public Optional<Stage> stageEtudiant(Long id) { return stages.findByEtudiantId(id); }
  public Stage stage(Long id) { return stages.findById(id).orElseThrow(); }
  public void affecter(Long etudiant, Long enseignant, Long entreprise, String sujet) {
    Stage s = stages.findByEtudiantId(etudiant).orElseGet(Stage::new);
    s.setEtudiant(etudiants.findById(etudiant).orElseThrow());
    s.setEnseignant(enseignants.findById(enseignant).orElseThrow());
    s.setEntreprise(entreprises.findById(entreprise).orElseThrow());
    s.setSujet(sujet); stages.save(s);
  }
  public void ajouterSuivi(Long stageId, TypeSuivi type, LocalDate date, String texte, Integer avancement) {
    Suivi x = new Suivi();
    x.setStage(stage(stageId)); x.setType(type); x.setDate(date == null ? LocalDate.now() : date); x.setTexte(texte);
    if (type == TypeSuivi.AVANCEMENT && avancement != null) x.getStage().setAvancement(Math.max(0, Math.min(100, avancement)));
    suivis.save(x);
  }
  private Suivi suivi(Long stageId, Long id) {
    return suivis.findById(id).filter(x -> x.getStage().getId().equals(stageId)).orElseThrow();
  }
  public void valider(Long stageId, Long id) { Suivi x = suivi(stageId, id); if (x.getType() == TypeSuivi.ETAPE) x.setValide(true); }
  public void retirer(Long stageId, Long id) { suivis.delete(suivi(stageId, id)); }
  public long avancementMoyen() {
	  return Math.round(stages.findAll().stream().mapToInt(Stage::getAvancement).average().orElse(0));
	}
	public long stagesTermines() {
	  return stages.findAll().stream().filter(s -> s.getAvancement() == 100).count();
	}
  public void demo() {
    if (etudiants.count() > 0) return;
    enregistrer("etudiants", null, "Amira Ben Salah", "amira@example.com");
    enregistrer("enseignants", null, "M. Trabelsi", "trabelsi@example.com");
    enregistrer("entreprises", null, "TechNova", "contact@example.com");
    affecter(etudiants.findAll().get(0).getId(), enseignants.findAll().get(0).getId(),
             entreprises.findAll().get(0).getId(), "Application de gestion de stock");
  }
}
