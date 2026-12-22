package tn.iit.stages.model;
import jakarta.persistence.*; import lombok.*; import java.time.LocalDate; import java.util.*;
@Entity @Getter @Setter
public class Stage {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
  private String sujet;
  private int avancement;
  @OneToOne(optional = false) private Etudiant etudiant;
  @ManyToOne(optional = false) private Enseignant enseignant;
  @ManyToOne(optional = false) private Entreprise entreprise;
  @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true) @OrderBy("date DESC, id DESC")
  private List<Suivi> suivis = new ArrayList<>();
}
