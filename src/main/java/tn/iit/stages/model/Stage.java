package tn.iit.stages.model;
import jakarta.persistence.*; import lombok.*; import java.time.LocalDate; import java.util.*;
@Entity @Getter @Setter
public class Stage {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
  @jakarta.validation.constraints.NotBlank
  @jakarta.validation.constraints.Size(max = 255)
  @Column(nullable = false, length = 255)
  private String sujet;
  @jakarta.validation.constraints.Min(0)
  @jakarta.validation.constraints.Max(100)
  @Column(nullable = false)
  private int avancement;
  @OneToOne(optional = false) @JoinColumn(name = "etudiant_id", nullable = false, unique = true)
  private Etudiant etudiant;
  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "enseignant_id", nullable = false)
  private Enseignant enseignant;
  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "entreprise_id", nullable = false)
  private Entreprise entreprise;
  @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
  @OrderBy("date DESC, id DESC")
  private List<Suivi> suivis = new ArrayList<>();
}
