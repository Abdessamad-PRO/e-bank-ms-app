package com.monprojet.ebankbot.controllers;

import com.monprojet.ebankbot.agents.EbankAIAgent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EbankChatbotController {
    private final EbankAIAgent ebankAIAgent;

    public EbankChatbotController(EbankAIAgent ebankAIAgent) {
        this.ebankAIAgent = ebankAIAgent;
    }

    @GetMapping("/chat")
    public String chat(
            @RequestParam(name="query", defaultValue = "Bonjour") String query,
            @RequestParam(name="conversationId", defaultValue = "default-user") String conversationId
    ){
        return ebankAIAgent.chat(query, conversationId);
    }
}