package ma.emsi.casebridge.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ma.emsi.casebridge.backend.enums.TypeGarantie;

import java.math.BigDecimal;

/**
 * Garantie attachée à un dossier : hypothèque, nantissement, etc. (US-05).
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class Garantie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeGarantie type;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal valeurEstimee;

    @Column(length = 1000)
    private String description;

    @ManyToOne
    @JoinColumn(name = "dossier_id", nullable = false)
    private Dossier dossier;
}
