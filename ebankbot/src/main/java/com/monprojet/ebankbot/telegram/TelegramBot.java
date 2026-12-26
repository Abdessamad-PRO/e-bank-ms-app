package com.monprojet.ebankbot.telegram;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

@Component
public class TelegramBot extends TelegramLongPollingBot {
    @Value("${telegram.token}")
    private String telegramBotToken;

    @Value("${telegram.username:EBankBot}")
    private String telegramBotUsername;

    private final CreditDialogue creditDialogue;

    public TelegramBot(CreditDialogue creditDialogue) {
        this.creditDialogue = creditDialogue;
    }

    @Override
    public String getBotUsername() {
        return telegramBotUsername;
    }

    @Override
    public String getBotToken() {
        return telegramBotToken;
    }

    @PostConstruct
    public void registerTelegramBot() {
        try {
            TelegramBotsApi api = new TelegramBotsApi(DefaultBotSession.class);
            api.registerBot(this);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onUpdateReceived(Update update) {
        // Vérification de la présence d'un message texte
        if (update.hasMessage() && update.getMessage().hasText()) {
            String userQuery = update.getMessage().getText();
            Long chatId = update.getMessage().getChatId();

            // Les commandes de credit sont gerees sans l'IA (conversation privee uniquement)
            String responseText = update.getMessage().getChat().isUserChat()
                    ? creditDialogue.traiter(String.valueOf(chatId), userQuery)
                    : null;
            if (responseText == null) {
                // L'assistant IA (acces aux donnees de tous les clients) n'est plus public
                responseText = "Commandes disponibles : /lier CODE, /credit, /statut, /annuler.";
            }

            // Préparation et envoi de la réponse à l'utilisateur
            SendMessage message = new SendMessage();
            message.setChatId(chatId.toString());
            message.setText(responseText);

            try {
                execute(message);
            } catch (TelegramApiException e) {
                e.printStackTrace();
            }
        }
    }
}