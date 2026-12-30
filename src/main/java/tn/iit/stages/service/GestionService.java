package tn.iit.stages.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.stages.model.Contact;
import tn.iit.stages.model.Stage;
import tn.iit.stages.model.TypeSuivi;

/**
 * Compatibilite avec les couches MVC et REST existantes.
 * Les responsabilites sont implementees dans les services specialises.
 */
@Service
@Transactional
@RequiredArgsConstructor
public class GestionService {
    private final ContactService contacts;
    private final StageService stages;
    private final SuiviService suivis;

    public List<Contact> contacts(String type) {
        return contacts.contacts(type);
    }

    public Contact contact(String type, Long id) {
        return contacts.contact(type, id);
    }

    public void enregistrer(String type, Long id, String nom, String email) {
        contacts.enregistrer(type, id, nom, email);
    }

    public void supprimer(String type, Long id) {
        contacts.supprimer(type, id);
    }

    public List<Stage> stages() {
        return stages.stages();
    }

    public List<Stage> stagesEnseignant(Long id) {
        return stages.stagesEnseignant(id);
    }

    public Optional<Stage> stageEtudiant(Long id) {
        return stages.stageEtudiant(id);
    }

    public Stage stage(Long id) {
        return stages.stage(id);
    }

    public void affecter(Long etudiant, Long enseignant, Long entreprise, String sujet) {
        stages.affecter(etudiant, enseignant, entreprise, sujet);
    }

    public void ajouterSuivi(Long stageId, TypeSuivi type, LocalDate date, String texte, Integer avancement) {
        suivis.ajouter(stageId, type, date, texte, avancement);
    }

    public void valider(Long stageId, Long id) {
        suivis.valider(stageId, id);
    }

    public void retirer(Long stageId, Long id) {
        suivis.retirer(stageId, id);
    }

    public long avancementMoyen() {
        return stages.avancementMoyen();
    }

    public long stagesTermines() {
        return stages.stagesTermines();
    }

    public void demo() {
        if (!contacts.contacts("etudiants").isEmpty()) return;
        enregistrer("etudiants", null, "Amira Ben Salah", "amira@example.com");
        enregistrer("enseignants", null, "M. Trabelsi", "trabelsi@example.com");
        enregistrer("entreprises", null, "TechNova", "contact@example.com");
        affecter(
                contacts.contacts("etudiants").get(0).getId(),
                contacts.contacts("enseignants").get(0).getId(),
                contacts.contacts("entreprises").get(0).getId(),
                "Application de gestion de stock"
        );
    }
}
