package tn.iit.stages.api.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import tn.iit.stages.model.TypeSuivi;

public record AjoutSuiviDTO(
    @NotNull(message = "Le type est obligatoire")
    TypeSuivi type,

    LocalDate date,

    @NotBlank(message = "La description est obligatoire")
    @Size(max = 1000, message = "Maximum 1000 caracteres")
    String texte,

    @Min(value = 0, message = "L'avancement doit etre compris entre 0 et 100")
    @Max(value = 100, message = "L'avancement doit etre compris entre 0 et 100")
    Integer avancement
) {
    @AssertTrue(message = "L'avancement est obligatoire pour le type AVANCEMENT")
    public boolean isAvancementValide() {
        return type != TypeSuivi.AVANCEMENT || avancement != null;
    }
}
