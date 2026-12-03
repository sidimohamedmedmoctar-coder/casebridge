package ma.emsi.casebridge.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ma.emsi.casebridge.backend.enums.StatutPaiement;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Encaissement reçu du client : saisi par l'Agent, validé par le Contrôleur (principe des 4 yeux).
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class Paiement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal montant;

    /** Jour où le client a payé. */
    @Column(nullable = false)
    private LocalDate datePaiement;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutPaiement statut = StatutPaiement.SAISI;

    private LocalDateTime dateValidation;

    @ManyToOne
    @JoinColumn(name = "dossier_id", nullable = false)
    private Dossier dossier;

    @ManyToOne
    @JoinColumn(name = "saisi_par_id", nullable = false)
    private Utilisateur saisiPar;

    @ManyToOne
    @JoinColumn(name = "valide_par_id")
    private Utilisateur validePar;
}
