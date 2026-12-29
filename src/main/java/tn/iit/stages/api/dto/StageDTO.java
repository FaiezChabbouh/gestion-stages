package tn.iit.stages.api.dto;

public record StageDTO(
    Long id,
    String sujet,
    int avancement,
    ContactDTO etudiant,
    ContactDTO enseignant,
    ContactDTO entreprise
) {}
