package com.monprojet.creditservice.events;

import com.monprojet.creditservice.entities.DemandeCredit;

import java.time.Instant;
import java.util.UUID;

public record CreditEvent(String eventId, String type, String reference, String clientId,
                          String statut, String motif, Instant date) {

    public static CreditEvent depot(DemandeCredit d) {
        return of("DEPOT", d, d.getDateDepot());
    }

    public static CreditEvent decision(DemandeCredit d) {
        return of("DECISION", d, d.getDateDecision());
    }

    private static CreditEvent of(String type, DemandeCredit d, Instant date) {
        return new CreditEvent(UUID.randomUUID().toString(), type, d.getReference(),
                d.getClientId(), d.getStatut().name(), d.getMotif(), date);
    }
}
