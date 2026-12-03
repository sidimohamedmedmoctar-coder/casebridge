package ma.emsi.casebridge.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ma.emsi.casebridge.backend.enums.TypeFrais;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Frais générés par la procédure. Les lettres et l'huissier sont à la charge du client ;
 * les honoraires d'avocat (10 %) sont payés par la banque.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class Frais {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeFrais typeFrais;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal montant;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime dateFrais;

    /** Vrai si le frais s'ajoute à la dette du client. */
    private boolean chargeClient;

    @ManyToOne
    @JoinColumn(name = "dossier_id", nullable = false)
    private Dossier dossier;
}
