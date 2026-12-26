package com.monprojet.ebankbot.discord;

import com.monprojet.ebankbot.telegram.CreditDialogue;
import com.zgamelogic.discord.annotations.DiscordController;
import com.zgamelogic.discord.annotations.DiscordMapping;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;

@DiscordController
public class DiscorBot {

    private final CreditDialogue dialogue;

    public DiscorBot(CreditDialogue dialogue) {
        this.dialogue = dialogue;
    }

    @DiscordMapping
    public void perform(MessageReceivedEvent event) {
        if (event.getAuthor().isBot()) return;
        // Messages prives uniquement : un salon est visible par d'autres personnes
        if (event.isFromGuild()) return;

        // Le prefixe distingue les identifiants Discord de ceux de Telegram
        String id = "discord-" + event.getAuthor().getId();
        String reponse = dialogue.traiter(id, event.getMessage().getContentRaw());
        if (reponse == null) {
            reponse = "Commandes disponibles : /lier CODE, /credit, /statut, /annuler.";
        }
        if (reponse.length() > 2000) {
            reponse = reponse.substring(0, 1997) + "...";
        }
        event.getChannel().sendMessage(reponse).queue();
    }
}
