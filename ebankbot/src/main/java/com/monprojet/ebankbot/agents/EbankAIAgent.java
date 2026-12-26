package com.monprojet.ebankbot.agents;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
public class EbankAIAgent {
    private final ChatClient chatClient;
    public EbankAIAgent(ChatClient.Builder chatClient,
                        ChatMemory chatMemory, ToolCallbackProvider tools,
                        CreditReadTools creditTools) {
        this.chatClient = chatClient
                .defaultSystem("""
                Vous assistez un conseiller de la banque E-Bank. Répondez en français.
                Pour toute question sur les clients, les comptes ou les demandes de crédit,
                appelez d'abord les outils, puis répondez à partir de leurs résultats.
                "Demandes de comptes" ou "demandes" désigne les demandes de crédit.
                Les montants sont en MAD. Présentez les listes en tableau Markdown.
                N'inventez aucune donnée. Si les outils ne permettent pas de répondre,
                dites-le et indiquez ce que vous pouvez faire.
                IMPORTANT — Devise :
                                    - Tous les montants sont en MAD (dh), JAMAIS en euros.
                                    - Si un outil retourne "€" ou "Solde (en €)", convertissez l'en-tête en "Montant (MAD)" et affichez les montants avec "MAD".
                IMPORTANT — Motif :
                                    - Le motif est OBLIGATOIRE pour chaque demande de crédit et c'est un TEXT NE MET JAMAIS DE DATE dans la case associée.
                
                Fonctionnement de l'application : le client dépose une demande de crédit
                (1000 à 1000000 MAD, 6 à 360 mois) depuis le site, Telegram ou Discord.
                Elle est "en attente" jusqu'à la décision motivée du conseiller dans
                la page Demandes. Le client est alors notifié.
                Avant de créer ou supprimer une donnée, demandez une confirmation.
                """)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .defaultTools(tools, creditTools)
                .build();
    }

    public String chat(String query, String conversationId) {
        return chatClient.prompt(query)
                // Utilisation explicite de la clé texte standard de Spring AI
                .advisors(advisorSpec -> advisorSpec.param("chat_memory_conversation_id", conversationId))
                .call()
                .content();
    }

    public Flux<String> chatStream(String query, String conversationId) {
        return chatClient.prompt(query)
                // Utilisation explicite de la clé texte standard de Spring AI
                .advisors(advisorSpec -> advisorSpec.param("chat_memory_conversation_id", conversationId))
                .stream()
                .content();
    }
}