package com.monprojet.creditservice.entities;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DemandeCredit {

    @Id
    private String reference;
    private String clientId;      // "sub" du token Keycloak
    private String clientNom;
    private BigDecimal montant;
    private int dureeMois;

    @Enumerated(EnumType.STRING)
    private Statut statut;
    @Enumerated(EnumType.STRING)
    @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.VARCHAR)
    private Canal canal;

    private String motif;
    private Instant dateDepot;
    private Instant dateDecision;

    @Version
    private Long version;         // empeche deux decisions simultanees

    public DemandeCredit(String clientId, String clientNom, BigDecimal montant, int dureeMois, Canal canal) {
        this.reference = "CR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.clientId = clientId;
        this.clientNom = clientNom;
        this.montant = montant;
        this.dureeMois = dureeMois;
        this.canal = canal;
        this.statut = Statut.EN_ATTENTE;
        this.dateDepot = Instant.now();
    }

    public void decider(Statut decision, String motif) {
        if (this.statut != Statut.EN_ATTENTE) {
            throw new IllegalStateException("Demande deja traitee");
        }
        this.statut = decision;
        this.motif = motif;
        this.dateDecision = Instant.now();
    }
}
