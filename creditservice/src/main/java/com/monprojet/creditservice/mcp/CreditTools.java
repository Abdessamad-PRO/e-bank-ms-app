package com.monprojet.creditservice.mcp;

import com.monprojet.creditservice.dto.DepotRequest;
import com.monprojet.creditservice.entities.Canal;
import com.monprojet.creditservice.entities.LienTelegram;
import com.monprojet.creditservice.services.DemandeService;
import com.monprojet.creditservice.services.LiaisonService;
import jakarta.validation.Validator;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.stream.Collectors;

@Component
public class CreditTools {

    private static final String NON_LIE = "ERREUR: compte non associe. Utilisez /lier CODE.";

    private final DemandeService demandes;
    private final LiaisonService liaisons;
    private final Validator validator;

    public CreditTools(DemandeService demandes, LiaisonService liaisons, Validator validator) {
        this.demandes = demandes;
        this.liaisons = liaisons;
        this.validator = validator;
    }

    @McpTool(name = "lier_compte_telegram", description = "Associe un chat Telegram a un client avec un code")
    public String lier(@McpToolParam(description = "code") String code,
                       @McpToolParam(description = "identifiant du chat") String chatId) {
        return liaisons.lier(code, chatId) ? "Compte associe." : "ERREUR: code invalide ou expire.";
    }

    @McpTool(name = "deposer_demande_credit", description = "Depose une demande de credit confirmee")
    public String deposer(@McpToolParam(description = "identifiant du chat") String chatId,
                          @McpToolParam(description = "montant") BigDecimal montant,
                          @McpToolParam(description = "duree en mois") int dureeMois) {
        LienTelegram lien = liaisons.trouver(chatId).orElse(null);
        if (lien == null) {
            return NON_LIE;
        }
        // Memes regles de validation que pour Angular
        DepotRequest request = new DepotRequest(montant, dureeMois);
        if (!validator.validate(request).isEmpty()) {
            return "ERREUR: montant (1000 a 1000000) ou duree (6 a 360 mois) invalide.";
        }
        return demandes.deposer(lien.getClientId(), lien.getClientNom(), request,
                        chatId.startsWith("discord-") ? Canal.DISCORD : Canal.TELEGRAM)
                .getReference();
    }

    @McpTool(name = "consulter_mes_demandes", description = "Statut des demandes du client associe au chat")
    public String mesDemandes(@McpToolParam(description = "identifiant du chat") String chatId) {
        LienTelegram lien = liaisons.trouver(chatId).orElse(null);
        if (lien == null) {
            return NON_LIE;
        }
        String liste = demandes.mesDemandes(lien.getClientId()).stream()
                .map(d -> d.getReference() + " : " + d.getMontant().toPlainString() + " DH, "
                        + d.getDureeMois() + " mois, " + d.getStatut()
                        + (d.getMotif() == null ? "" : " (" + d.getMotif() + ")"))
                .collect(Collectors.joining("\n"));
        return liste.isEmpty() ? "Aucune demande." : liste;
    }

    @McpTool(name = "lister_demandes_credit", description = "Toutes les demandes de credit")
    public String toutes() {
        String liste = demandes.toutes().stream()
                .map(d -> d.getReference() + " | client " + d.getClientNom() + " | " + d.getMontant().toPlainString()
                        + " MAD | " + d.getDureeMois() + " mois | " + d.getStatut() + " | " + d.getCanal()
                        + " | depot " + d.getDateDepot() + (d.getMotif() == null ? "" : " | motif " + d.getMotif()))
                .collect(Collectors.joining("\n"));
        return liste.isEmpty() ? "Aucune demande." : liste;
    }

    @McpTool(name = "statistiques_demandes_credit", description = "Compteurs et delai moyen de decision")
    public String statistiques() {
        var t = demandes.tableauDeBord(null, null);
        return "En attente : " + t.enAttente() + ", acceptees : " + t.acceptees() + ", refusees : "
                + t.refusees() + ", delai moyen en secondes : " + t.delaiMoyenSecondes();
    }
}
