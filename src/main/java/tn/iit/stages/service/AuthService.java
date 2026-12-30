package tn.iit.stages.service;

import java.util.Locale;
import java.util.NoSuchElementException;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import tn.iit.stages.model.RoleUtilisateur;
import tn.iit.stages.model.Utilisateur;
import tn.iit.stages.repository.UtilisateurRepository;

@Service
@Transactional
@RequiredArgsConstructor
public class AuthService {
    private final UtilisateurRepository utilisateurs;
    private final GestionService gestion;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public void initialiser() {
        enregistrer("admin", "admin123", RoleUtilisateur.ADMIN, "Administrateur", null);
        gestion.contacts("etudiants").stream()
                .filter(c -> c.getEmail().equalsIgnoreCase("amira@example.com"))
                .findFirst()
                .ifPresent(c -> enregistrerSiAbsent(c.getEmail(), "etudiant123",
                        RoleUtilisateur.ETUDIANT, c.getNom(), c.getId()));
        gestion.contacts("enseignants").stream()
                .filter(c -> c.getEmail().equalsIgnoreCase("trabelsi@example.com"))
                .findFirst()
                .ifPresent(c -> enregistrerSiAbsent(c.getEmail(), "enseignant123",
                        RoleUtilisateur.ENSEIGNANT, c.getNom(), c.getId()));
    }

    public Utilisateur authentifier(String identifiant, String motDePasse, String role) {
        RoleUtilisateur roleUtilisateur = switch (role.toLowerCase(Locale.ROOT)) {
            case "admin" -> RoleUtilisateur.ADMIN;
            case "enseignant" -> RoleUtilisateur.ENSEIGNANT;
            case "etudiant" -> RoleUtilisateur.ETUDIANT;
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Le role utilisateur est invalide");
        };

        Utilisateur utilisateur = utilisateurs
                .findByIdentifiantIgnoreCaseAndRole(identifiant, roleUtilisateur)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                        "Identifiants ou mot de passe incorrects"));
        if (!passwordEncoder.matches(motDePasse, utilisateur.getMotDePasseHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                    "Identifiants ou mot de passe incorrects");
        }
        return utilisateur;
    }

    public void enregistrer(String identifiant, String motDePasse, RoleUtilisateur role,
                            String nom, Long contactId) {
        if (motDePasse == null || motDePasse.isBlank()) return;
        Utilisateur utilisateur = utilisateurs
                .findByIdentifiantIgnoreCaseAndRole(identifiant, role)
                .orElseGet(Utilisateur::new);
        utilisateur.setIdentifiant(identifiant);
        utilisateur.setMotDePasseHash(passwordEncoder.encode(motDePasse));
        utilisateur.setRole(role);
        utilisateur.setNom(nom);
        utilisateur.setContactId(contactId);
        utilisateurs.save(utilisateur);
    }

    private void enregistrerSiAbsent(String identifiant, String motDePasse, RoleUtilisateur role,
                                     String nom, Long contactId) {
        if (utilisateurs.findByIdentifiantIgnoreCaseAndRole(identifiant, role).isEmpty()) {
            enregistrer(identifiant, motDePasse, role, nom, contactId);
        }
    }

    public void connecterContact(String type, String email, String motDePasse, String nom, Long contactId) {
        RoleUtilisateur role = switch (type) {
            case "enseignants" -> RoleUtilisateur.ENSEIGNANT;
            case "etudiants" -> RoleUtilisateur.ETUDIANT;
            default -> null;
        };
        if (role != null) enregistrer(email, motDePasse, role, nom, contactId);
    }
}
