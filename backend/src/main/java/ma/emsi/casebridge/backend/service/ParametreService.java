package ma.emsi.casebridge.backend.service;

import lombok.RequiredArgsConstructor;
import ma.emsi.casebridge.backend.entity.Parametre;
import ma.emsi.casebridge.backend.repository.ParametreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Lecture des paramètres modifiables par l'Administrateur : frais fixes, taux des honoraires, délais de relance.
 * Les valeurs sont relues en base à chaque utilisation : une modification s'applique tout de suite, sans redémarrage.
 */
@Service
@RequiredArgsConstructor
public class ParametreService {

    public static final String FRAIS_LETTRE_SIMPLE = "FRAIS_LETTRE_SIMPLE";
    public static final String FRAIS_LETTRE_AR = "FRAIS_LETTRE_AR";
    public static final String FRAIS_HUISSIER = "FRAIS_HUISSIER";
    public static final String TAUX_HONORAIRES = "TAUX_HONORAIRES";
    public static final String DELAI_RELANCE_1 = "DELAI_RELANCE_1";
    public static final String DELAI_RELANCE_2 = "DELAI_RELANCE_2";

    private final ParametreRepository parametreRepository;

    /** Toutes les règles chiffrées de la procédure, lues en une seule requête. */
    @Transactional(readOnly = true)
    public ReglesProcedure reglesProcedure() {
        Map<String, BigDecimal> valeurs = parametreRepository.findAll().stream()
                .collect(Collectors.toMap(Parametre::getCle, Parametre::getValeur));
        return new ReglesProcedure(
                lire(valeurs, DELAI_RELANCE_1).intValue(),
                lire(valeurs, DELAI_RELANCE_2).intValue(),
                lire(valeurs, FRAIS_LETTRE_SIMPLE),
                lire(valeurs, FRAIS_LETTRE_AR),
                lire(valeurs, FRAIS_HUISSIER),
                lire(valeurs, TAUX_HONORAIRES));
    }

    private static BigDecimal lire(Map<String, BigDecimal> valeurs, String cle) {
        BigDecimal valeur = valeurs.get(cle);
        if (valeur == null) {
            throw new IllegalStateException("Paramètre manquant en base : " + cle);
        }
        return valeur;
    }
}
