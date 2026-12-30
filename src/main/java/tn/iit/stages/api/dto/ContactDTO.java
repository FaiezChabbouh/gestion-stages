package tn.iit.stages.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import com.fasterxml.jackson.annotation.JsonProperty;

public record ContactDTO(
    Long id,

    @NotBlank(message = "Le nom est obligatoire")
    String nom,

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Email invalide")
    String email,

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    String motDePasse
) {
    public ContactDTO(Long id, String nom, String email) {
        this(id, nom, email, null);
    }
}