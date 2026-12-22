package tn.iit.stages.model;
import jakarta.persistence.*; import lombok.*; import java.time.LocalDate; import java.util.*;
@Entity @Getter @Setter
public class Suivi {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
  @Enumerated(EnumType.STRING) private TypeSuivi type;
  private LocalDate date;
  @Column(length = 1000) private String texte;
  private boolean valide;
  @ManyToOne(optional = false) private Stage stage;
}
