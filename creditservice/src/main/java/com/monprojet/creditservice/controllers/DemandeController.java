package com.monprojet.creditservice.controllers;

import com.monprojet.creditservice.dto.*;
import com.monprojet.creditservice.entities.*;
import com.monprojet.creditservice.services.DemandeService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/credits")
public class DemandeController {

    private final DemandeService service;

    public DemandeController(DemandeService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('CLIENT')")
    public DemandeCredit deposer(@Valid @RequestBody DepotRequest request, JwtAuthenticationToken auth) {
        return service.deposer(auth.getToken().getSubject(),
                auth.getToken().getClaimAsString("preferred_username"),
                request, Canal.ANGULAR);
    }

    @GetMapping("/mes-demandes")
    @PreAuthorize("hasRole('CLIENT')")
    public List<DemandeCredit> mesDemandes(JwtAuthenticationToken auth) {
        return service.mesDemandes(auth.getToken().getSubject());
    }

    @GetMapping
    @PreAuthorize("hasRole('CONSEILLER')")
    public List<DemandeCredit> toutes() {
        return service.toutes();
    }

    @GetMapping("/{reference}")
    @PreAuthorize("hasAnyRole('CLIENT','CONSEILLER')")
    public DemandeCredit consulter(@PathVariable String reference, Authentication auth) {
        boolean conseiller = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_CONSEILLER"));
        String userId = ((JwtAuthenticationToken) auth).getToken().getSubject();
        return service.consulter(reference, userId, conseiller);
    }

    @PutMapping("/{reference}/decision")
    @PreAuthorize("hasRole('CONSEILLER')")
    public DemandeCredit decider(@PathVariable String reference, @Valid @RequestBody DecisionRequest request) {
        return service.decider(reference, request);
    }

    @GetMapping("/tableau-de-bord")
    @PreAuthorize("hasRole('CONSEILLER')")
    public TableauDeBord tableauDeBord(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate du,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate au) {
        return service.tableauDeBord(du, au);
    }
}
