package ma.emsi.casebridge.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ma.emsi.casebridge.backend.enums.TypeAction;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Étape de procédure horodatée (relance, transfert, huissier, tribunal, clôture).
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class ActionProcedure {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeAction typeAction;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime dateAction;

    @Column(length = 1000)
    private String commentaire;

    @ManyToOne
    @JoinColumn(name = "dossier_id", nullable = false)
    private Dossier dossier;

    @ManyToOne
    @JoinColumn(name = "auteur_id", nullable = false)
    private Utilisateur auteur;
}
