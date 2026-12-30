package tn.iit.stages.api.dto;

public record LoginResponseDTO(
    String role,
    String nom,
    String identifiant,
    Long id
) {}
