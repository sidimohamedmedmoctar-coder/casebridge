package ma.emsi.casebridge.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ma.emsi.casebridge.backend.enums.RoleUtilisateur;

/**
 * Compte d'accès à l'application. Le mot de passe est stocké haché (BCrypt), jamais en clair.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String motDePasse;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RoleUtilisateur role;

    private boolean actif = true;

    /** Renseigné uniquement pour un compte AVOCAT : son cabinet. */
    @ManyToOne
    @JoinColumn(name = "cabinet_id")
    private CabinetAvocat cabinet;
}
