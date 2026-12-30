package tn.iit.stages.api.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginDTO(
    @NotBlank(message = "L'identifiant est obligatoire")
    String identifiant,

    @NotBlank(message = "Le mot de passe est obligatoire")
    String motDePasse,

    @NotBlank(message = "Le role est obligatoire")
    String role
) {}
