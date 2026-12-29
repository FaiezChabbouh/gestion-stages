package tn.iit.stages.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record AffectationDTO(
    @NotNull(message = "L'identifiant de l'etudiant est obligatoire")
    @Positive(message = "L'identifiant de l'etudiant doit etre positif")
    Long etudiant,

    @NotNull(message = "L'identifiant de l'enseignant est obligatoire")
    @Positive(message = "L'identifiant de l'enseignant doit etre positif")
    Long enseignant,

    @NotNull(message = "L'identifiant de l'entreprise est obligatoire")
    @Positive(message = "L'identifiant de l'entreprise doit etre positif")
    Long entreprise,

    @NotBlank(message = "Le sujet est obligatoire")
    @Size(max = 255, message = "Maximum 255 caracteres")
    String sujet
) {}
