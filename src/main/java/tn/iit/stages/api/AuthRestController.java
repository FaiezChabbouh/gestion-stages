package tn.iit.stages.api;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import tn.iit.stages.api.dto.LoginDTO;
import tn.iit.stages.api.dto.LoginResponseDTO;
import tn.iit.stages.model.Utilisateur;
import tn.iit.stages.service.AuthService;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthRestController {
    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@Valid @RequestBody LoginDTO login) {
        Utilisateur utilisateur = authService.authentifier(
                login.identifiant(),
                login.motDePasse(),
                login.role()
        );
        return ResponseEntity.ok(new LoginResponseDTO(
                utilisateur.getRole().name().toLowerCase(),
                utilisateur.getNom(),
                utilisateur.getIdentifiant(),
                utilisateur.getContactId()
        ));
    }
}
