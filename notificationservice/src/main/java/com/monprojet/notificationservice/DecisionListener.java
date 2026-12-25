package com.monprojet.notificationservice;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
public class DecisionListener {

    private final NotificationRepository repository;
    private final ObjectMapper mapper;

    public DecisionListener(NotificationRepository repository, ObjectMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @KafkaListener(topics = "credit-events")
    public void consommer(String json) {
        CreditEvent event = mapper.readValue(json, CreditEvent.class);
        if (!"DECISION".equals(event.type()) || repository.existsByEventId(event.eventId())) {
            return;
        }
        String resultat = "ACCEPTEE".equals(event.statut()) ? "acceptée" : "refusée";
        repository.save(new Notification(event.eventId(), event.clientId(), event.reference(),
                "Votre demande " + event.reference() + " a été " + resultat + ". Motif : " + event.motif(),
                event.date()));
    }
}
