package tn.iit.stages.api.dto;

import java.time.LocalDate;
import tn.iit.stages.model.TypeSuivi;
import jakarta.validation.constraints.*;

public record SuiviDTO(
    Long id,

    @NotNull(message = "Le type est obligatoire")
    TypeSuivi type,

    LocalDate date,

    @NotBlank(message = "La description est obligatoire")
    @Size(max = 1000, message = "Maximum 1000 caractères")
    String texte,

    boolean valide
) {}