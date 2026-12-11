package ma.emsi.casebridge.backend.service;

import ma.emsi.casebridge.backend.entity.Dossier;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * Règles chiffrées de la procédure, issues des paramètres (valeurs modifiables par l'Administrateur).
 *
 * @param delaiRelance1     jours après l'échéance impayée pour la relance 1 (7 par défaut)
 * @param delaiRelance2     jours après l'échéance impayée pour la relance 2 (15 par défaut)
 * @param fraisLettreSimple frais de la relance 1, à la charge du client
 * @param fraisLettreAR     frais de la relance 2 (lettre recommandée avec accusé de réception), à la charge du client
 * @param fraisHuissier     frais de la relance par huissier (phase contentieuse), à la charge du client
 * @param tauxHonoraires    taux des honoraires de l'avocat (0,10), payés par la banque
 */
public record ReglesProcedure(int delaiRelance1, int delaiRelance2, BigDecimal fraisLettreSimple,
                              BigDecimal fraisLettreAR, BigDecimal fraisHuissier, BigDecimal tauxHonoraires) {

    /** Date à partir de laquelle la relance 1 est possible et attendue : échéance + 7 jours. */
    public LocalDate dateRelance1(Dossier dossier) {
        return dossier.getDateEcheance().plusDays(delaiRelance1);
    }

    /** Date à partir de laquelle la relance 2 est possible et attendue : échéance + 15 jours. */
    public LocalDate dateRelance2(Dossier dossier) {
        return dossier.getDateEcheance().plusDays(delaiRelance2);
    }

    /** Honoraires de l'avocat : taux × montant initial, arrondi au centime. */
    public BigDecimal honoraires(Dossier dossier) {
        return dossier.getMontantInitial().multiply(tauxHonoraires).setScale(2, RoundingMode.HALF_UP);
    }
}
