package tn.iit.stages.service;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.stages.model.Contact;
import tn.iit.stages.model.Enseignant;
import tn.iit.stages.model.Entreprise;
import tn.iit.stages.model.Etudiant;
import tn.iit.stages.repository.EnseignantRepository;
import tn.iit.stages.repository.EntrepriseRepository;
import tn.iit.stages.repository.EtudiantRepository;

@Service
@Transactional
@RequiredArgsConstructor
public class ContactService {
    private final EtudiantRepository etudiants;
    private final EnseignantRepository enseignants;
    private final EntrepriseRepository entreprises;

    public List<Contact> contacts(String type) {
        return new ArrayList<>(switch (type) {
            case "etudiants" -> etudiants.findAll();
            case "enseignants" -> enseignants.findAll();
            case "entreprises" -> entreprises.findAll();
            default -> throw new NoSuchElementException("Rubrique inconnue");
        });
    }

    public Contact contact(String type, Long id) {
        return switch (type) {
            case "etudiants" -> etudiants.findById(id).map(c -> (Contact) c).orElseThrow();
            case "enseignants" -> enseignants.findById(id).map(c -> (Contact) c).orElseThrow();
            case "entreprises" -> entreprises.findById(id).map(c -> (Contact) c).orElseThrow();
            default -> throw new NoSuchElementException("Rubrique inconnue");
        };
    }

    public void enregistrer(String type, Long id, String nom, String email) {
        switch (type) {
            case "etudiants" -> {
                Etudiant contact = id == null ? new Etudiant() : etudiants.findById(id).orElseThrow();
                contact.setNom(nom);
                contact.setEmail(email);
                etudiants.save(contact);
            }
            case "enseignants" -> {
                Enseignant contact = id == null ? new Enseignant() : enseignants.findById(id).orElseThrow();
                contact.setNom(nom);
                contact.setEmail(email);
                enseignants.save(contact);
            }
            case "entreprises" -> {
                Entreprise contact = id == null ? new Entreprise() : entreprises.findById(id).orElseThrow();
                contact.setNom(nom);
                contact.setEmail(email);
                entreprises.save(contact);
            }
            default -> throw new NoSuchElementException("Rubrique inconnue");
        }
    }

    public void supprimer(String type, Long id) {
        switch (type) {
            case "etudiants" -> etudiants.deleteById(id);
            case "enseignants" -> enseignants.deleteById(id);
            case "entreprises" -> entreprises.deleteById(id);
            default -> throw new NoSuchElementException("Rubrique inconnue");
        }
    }
}
