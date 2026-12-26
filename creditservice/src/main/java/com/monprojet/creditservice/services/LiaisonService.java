package com.monprojet.creditservice.services;

import com.monprojet.creditservice.entities.*;
import com.monprojet.creditservice.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Optional;

@Service
@Transactional
public class LiaisonService {

    private final CodeLiaisonRepository codes;
    private final LienTelegramRepository liens;
    private final SecureRandom random = new SecureRandom();

    public LiaisonService(CodeLiaisonRepository codes, LienTelegramRepository liens) {
        this.codes = codes;
        this.liens = liens;
    }

    // Appele depuis Angular par un client authentifie
    public String genererCode(String clientId, String clientNom) {
        byte[] bytes = new byte[4];
        random.nextBytes(bytes);
        String code = HexFormat.of().withUpperCase().formatHex(bytes);
        codes.save(new CodeLiaison(code, clientId, clientNom, Instant.now().plusSeconds(300)));
        return code;
    }

    // Code a usage unique, valable 5 minutes
    public boolean lier(String code, String chatId) {
        CodeLiaison liaison = codes.findById(code.trim().toUpperCase()).orElse(null);
        if (liaison == null || liaison.getExpiration().isBefore(Instant.now())) {
            return false;
        }
        // Un lien par messagerie : lier Discord ne supprime pas Telegram
        if (chatId.startsWith("discord-")) {
            liens.deleteByClientIdAndChatIdLike(liaison.getClientId(), "discord-%");
        } else {
            liens.deleteByClientIdAndChatIdNotLike(liaison.getClientId(), "discord-%");
        }
        liens.flush();
        liens.save(new LienTelegram(chatId, liaison.getClientId(), liaison.getClientNom()));
        codes.delete(liaison);
        return true;
    }

    public Optional<LienTelegram> trouver(String chatId) {
        return liens.findById(chatId);
    }
}
