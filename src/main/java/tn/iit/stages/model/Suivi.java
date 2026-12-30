package tn.iit.stages.model;
import jakarta.persistence.*; import lombok.*; import java.time.LocalDate; import java.util.*;
@Entity @Getter @Setter
public class Suivi {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private TypeSuivi type;
  private LocalDate date;
  @Column(nullable = false, length = 1000)
  @jakarta.validation.constraints.NotBlank
  @jakarta.validation.constraints.Size(max = 1000)
  private String texte;
  @Column(nullable = false)
  private boolean valide;
  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "stage_id", nullable = false)
  private Stage stage;
}
