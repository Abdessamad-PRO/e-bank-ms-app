package com.monprojet.ebankbot.agents;

import com.monprojet.ebankbot.telegram.CreditMcpClient;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.util.Map;

// Lecture seule : l'IA ne peut ni deposer ni lier un compte
@Component
public class CreditReadTools {

    private final CreditMcpClient mcp;

    public CreditReadTools(CreditMcpClient mcp) {
        this.mcp = mcp;
    }

    @Tool(description = "Liste toutes les demandes de credit avec client, montant en MAD , duree, statut, canal et motif")
    public String listerDemandesCredit() {
        return mcp.appeler("lister_demandes_credit", Map.of());
    }

    @Tool(description = "Nombre de demandes de credit par statut et delai moyen de decision")
    public String statistiquesCredit() {
        return mcp.appeler("statistiques_demandes_credit", Map.of());
    }
}
