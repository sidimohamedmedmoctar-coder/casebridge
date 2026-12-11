package ma.emsi.casebridge.backend.dto;

import ma.emsi.casebridge.backend.entity.ActionProcedure;
import ma.emsi.casebridge.backend.enums.TypeAction;

import java.time.LocalDateTime;

/** Étape horodatée de la procédure, avec son auteur (historique du dossier). */
public record ActionProcedureResponse(Long id, TypeAction typeAction, LocalDateTime dateAction, String commentaire,
                                      String auteurNom) {

    public static ActionProcedureResponse from(ActionProcedure a) {
        return new ActionProcedureResponse(a.getId(), a.getTypeAction(), a.getDateAction(), a.getCommentaire(),
                a.getAuteur().getNom());
    }
}
