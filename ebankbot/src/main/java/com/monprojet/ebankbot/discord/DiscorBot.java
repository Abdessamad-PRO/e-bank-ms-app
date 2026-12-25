package com.monprojet.ebankbot.discord;

import com.zgamelogic.discord.annotations.DiscordController;
import com.zgamelogic.discord.annotations.DiscordMapping;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;

@DiscordController
public class DiscorBot {

    // Aucun compte Discord n'est associe a une identite E-Bank : pas d'acces aux donnees
    @DiscordMapping
    public void perform(MessageReceivedEvent event) {
        if (event.getAuthor().isBot()) return;
        event.getChannel().sendMessage("Assistant disponible uniquement dans l'application E-Bank.").queue();
    }
}
