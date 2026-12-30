package tn.iit.stages.api;

import java.util.List;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import tn.iit.stages.api.dto.ContactDTO;
import tn.iit.stages.model.Contact;
import tn.iit.stages.service.GestionService;
import tn.iit.stages.service.AuthService;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ContactRestController {

    private final GestionService service;
    private final AuthService authService;

    @GetMapping("/{type:etudiants|enseignants|entreprises}")
    public List<ContactDTO> liste(@PathVariable String type) {

        return service.contacts(type)
                .stream()
                .map(this::toDTO)
                .toList();
    }

    @GetMapping("/{type:etudiants|enseignants|entreprises}/{id}")
    public ContactDTO detail(@PathVariable String type, @PathVariable Long id) {
        return toDTO(service.contact(type, id));
    }

    @PostMapping("/{type:etudiants|enseignants|entreprises}")
    public ResponseEntity<Void> creer(
            @PathVariable String type,
            @Valid @RequestBody ContactDTO contact) {
        service.enregistrer(type, null, contact.nom(), contact.email());
        Contact cree = service.contacts(type).stream()
                .filter(c -> c.getEmail().equalsIgnoreCase(contact.email()))
                .findFirst()
                .orElseThrow();
        authService.connecterContact(type, contact.email(), contact.motDePasse(),
                contact.nom(), cree.getId());
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PutMapping("/{type:etudiants|enseignants|entreprises}/{id}")
    public ResponseEntity<Void> modifier(
            @PathVariable String type,
            @PathVariable Long id,
            @Valid @RequestBody ContactDTO contact) {
        service.enregistrer(type, id, contact.nom(), contact.email());
        authService.connecterContact(type, contact.email(), contact.motDePasse(),
                contact.nom(), id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{type:etudiants|enseignants|entreprises}/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable String type, @PathVariable Long id) {
        service.contact(type, id);
        service.supprimer(type, id);
        return ResponseEntity.noContent().build();
    }

    private ContactDTO toDTO(Contact contact) {
        return new ContactDTO(
                contact.getId(),
                contact.getNom(),
                contact.getEmail()
        );
    }
}