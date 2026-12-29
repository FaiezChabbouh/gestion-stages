package tn.iit.stages.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ContactDTO(
    Long id,

    @NotBlank(message = "Le nom est obligatoire")
    String nom,

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Email invalide")
    String email
) {}