package com.monprojet.creditservice.controllers;

import com.monprojet.creditservice.services.LiaisonService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class TelegramController {

    private final LiaisonService service;

    public TelegramController(LiaisonService service) {
        this.service = service;
    }

    @PostMapping("/telegram/code")
    @PreAuthorize("hasRole('CLIENT')")
    public Map<String, String> code(JwtAuthenticationToken auth) {
        return Map.of("code", service.genererCode(auth.getToken().getSubject(),
                auth.getToken().getClaimAsString("preferred_username")));
    }
}
