package tn.iit.stages.model;
import jakarta.persistence.*; import lombok.*; import java.time.LocalDate; import java.util.*;
@MappedSuperclass @Getter @Setter
public abstract class Contact {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
  private String nom;
  private String email;
}
