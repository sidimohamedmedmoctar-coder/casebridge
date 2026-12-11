package ma.emsi.casebridge.backend.dto;

import ma.emsi.casebridge.backend.entity.Dossier;
import ma.emsi.casebridge.backend.service.ReglesProcedure;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Timer de la phase amiable (US-06). Il est recalculé à chaque affichage et n'est jamais enregistré en base
 * (règle validée n° 3) : vert tant que la date limite n'est pas dépassée, rouge ensuite.
 *
 * @param etape          prochaine étape attendue : RELANCE_1, RELANCE_2, TRANSFERT (après la relance 2) ou SOLDE
 * @param dateLimite     pour une relance : date à partir de laquelle elle est possible et attendue
 * @param joursRestants  jours avant la date limite (négatif : nombre de jours de retard)
 * @param enRetard       indicateur rouge : la date limite est dépassée
 * @param actionPossible l'étape peut être déclenchée maintenant
 * @param montantPrevu   frais de la prochaine relance (client) ou honoraires du transfert (banque)
 */
public record TimerResponse(String etape, LocalDate dateLimite, Long joursRestants, boolean enRetard,
                            boolean actionPossible, BigDecimal montantPrevu) {

    /** Timer d'un dossier, ou null quand il n'y en a plus (phase contentieuse, dossier clôturé). */
    public static TimerResponse calculer(Dossier dossier, ReglesProcedure regles, LocalDate aujourdhui) {
        if (dossier.getStatut().estCloture()) {
            return null;
        }
        if (dossier.getMontantRestant().signum() <= 0) {
            return new TimerResponse("SOLDE", null, null, false, false, null);
        }
        return switch (dossier.getStatut()) {
            case AMIABLE ->
                    relance("RELANCE_1", regles.dateRelance1(dossier), aujourdhui, regles.fraisLettreSimple());
            case AMIABLE_RELANCE_1 ->
                    relance("RELANCE_2", regles.dateRelance2(dossier), aujourdhui, regles.fraisLettreAR());
            case AMIABLE_RELANCE_2 ->
                    new TimerResponse("TRANSFERT", null, null, false, true, regles.honoraires(dossier));
            default -> null;
        };
    }

    private static TimerResponse relance(String etape, LocalDate dateLimite, LocalDate aujourdhui, BigDecimal frais) {
        long jours = ChronoUnit.DAYS.between(aujourdhui, dateLimite);
        return new TimerResponse(etape, dateLimite, jours, jours < 0, jours <= 0, frais);
    }
}
