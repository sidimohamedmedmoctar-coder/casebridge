package ma.emsi.casebridge.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ma.emsi.casebridge.backend.enums.TypeClient;

/**
 * Client débiteur de la banque (US-03).
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nomRaisonSociale;

    /** CIN pour une personne physique, ICE pour une personne morale. */
    @Column(nullable = false, unique = true)
    private String cinOuICE;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeClient type;
}
