package com.monprojet.notificationservice;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Getter
@NoArgsConstructor
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String eventId;           // garantit l'absence de doublon

    private String clientId;
    private String reference;
    private String message;
    private Instant date;

    public Notification(String eventId, String clientId, String reference, String message, Instant date) {
        this.eventId = eventId;
        this.clientId = clientId;
        this.reference = reference;
        this.message = message;
        this.date = date;
    }
}
