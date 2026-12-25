package com.monprojet.notificationservice;

import java.time.Instant;

public record CreditEvent(String eventId, String type, String reference, String clientId,
                          String statut, String motif, Instant date) {
}
