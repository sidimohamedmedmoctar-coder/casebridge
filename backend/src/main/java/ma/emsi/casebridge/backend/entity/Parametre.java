package ma.emsi.casebridge.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Parametre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String cle;          // ex. FRAIS_LETTRE_SIMPLE

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal valeur;   // ex. 50.00 ou 0.10
}