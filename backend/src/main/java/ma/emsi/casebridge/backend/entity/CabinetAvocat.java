package ma.emsi.casebridge.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Cabinet d'avocats partenaire, auquel un dossier est transféré en phase contentieuse (US-16).
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class CabinetAvocat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nomCabinet;

    @Column(nullable = false)
    private String ville;
}
