package com.monprojet.ebankbot.telegram;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class CreditDialogue {

    private static final Logger log = LoggerFactory.getLogger(CreditDialogue.class);

    private record Saisie(BigDecimal montant, Integer duree) {}

    // En memoire : un echange interrompu ne cree rien
    private final Map<Long, Saisie> saisies = new ConcurrentHashMap<>();
    private final CreditMcpClient mcp;

    public CreditDialogue(CreditMcpClient mcp) {
        this.mcp = mcp;
    }

    /** Retourne la reponse, ou null si le message ne concerne pas le credit. */
    public String traiter(long chatId, String texte) {
        String message = texte.trim();
        String id = String.valueOf(chatId);

        if (message.equalsIgnoreCase("/annuler")) {
            saisies.remove(chatId);
            return "Demande annulee. Rien n'a ete enregistre.";
        }
        if (message.startsWith("/lier")) {
            saisies.remove(chatId);
            String code = message.substring(5).trim();
            if (code.isEmpty()) return "Envoyez : /lier VOTRE_CODE";
            return appeler("lier_compte_telegram", Map.of("code", code, "chatId", id));
        }
        if (message.equalsIgnoreCase("/statut")) {
            return appeler("consulter_mes_demandes", Map.of("chatId", id));
        }
        if (message.equalsIgnoreCase("/credit")) {
            saisies.put(chatId, new Saisie(null, null));
            return "Quel montant souhaitez-vous (DH) ? (/annuler pour arreter)";
        }

        Saisie saisie = saisies.get(chatId);
        if (saisie == null) return null;

        if (saisie.montant() == null) {
            try {
                BigDecimal montant = new BigDecimal(message.replace(" ", "").replace(",", "."));
                if (montant.compareTo(BigDecimal.valueOf(1000)) < 0
                        || montant.compareTo(BigDecimal.valueOf(1_000_000)) > 0) {
                    return "Le montant doit etre entre 1000 et 1000000 DH.";
                }
                saisies.put(chatId, new Saisie(montant, null));
                return "Sur combien de mois ? (6 a 360)";
            } catch (NumberFormatException e) {
                return "Entrez un nombre, par exemple 50000.";
            }
        }
        if (saisie.duree() == null) {
            try {
                int duree = Integer.parseInt(message);
                if (duree < 6 || duree > 360) return "La duree doit etre entre 6 et 360 mois.";
                saisies.put(chatId, new Saisie(saisie.montant(), duree));
                return "Recapitulatif : " + saisie.montant().toPlainString() + " DH sur " + duree
                        + " mois.\nRepondez CONFIRMER pour deposer, ou /annuler.";
            } catch (NumberFormatException e) {
                return "Entrez un nombre de mois, par exemple 24.";
            }
        }
        if (!message.equalsIgnoreCase("CONFIRMER")) {
            return "Repondez CONFIRMER ou /annuler.";
        }
        saisies.remove(chatId);   // evite un double depot
        String reponse = appeler("deposer_demande_credit", Map.of(
                "chatId", id, "montant", saisie.montant(), "dureeMois", saisie.duree()));
        return reponse.startsWith("CR-") ? "Demande enregistree. Reference : " + reponse : reponse;
    }

    private String appeler(String outil, Map<String, Object> arguments) {
        try {
            return mcp.appeler(outil, arguments);
        } catch (Exception e) {
            log.error("Appel MCP {} en echec", outil, e);
            return "Service de credit indisponible. Verifiez avec /statut avant de recommencer.";
        }
    }
}
