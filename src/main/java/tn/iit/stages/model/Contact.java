package tn.iit.stages.model;
import jakarta.persistence.*; import lombok.*; import java.time.LocalDate; import java.util.*;
@MappedSuperclass @Getter @Setter
public abstract class Contact {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
  @jakarta.validation.constraints.NotBlank
  @jakarta.persistence.Column(nullable = false, length = 255)
  private String nom;
  @jakarta.validation.constraints.Email
  @jakarta.validation.constraints.NotBlank
  @jakarta.persistence.Column(nullable = false, unique = true, length = 255)
  private String email;
}
