package com.monprojet.creditservice.events;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import tools.jackson.databind.ObjectMapper;

@Component
public class CreditEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(CreditEventPublisher.class);

    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper mapper;

    public CreditEventPublisher(KafkaTemplate<String, String> kafka, ObjectMapper mapper) {
        this.kafka = kafka;
        this.mapper = mapper;
    }

    // Appele uniquement APRES l'enregistrement reussi en base
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publier(CreditEvent event) {
        try {
            kafka.send("credit-events", event.reference(), mapper.writeValueAsString(event))
                    .whenComplete((result, error) -> {
                        if (error != null) log.error("Evenement non publie : {}", event, error);
                    });
        } catch (Exception e) {
            // La demande est deja enregistree : on ne fait pas echouer la requete
            log.error("Evenement non publie : {}", event, e);
        }
    }
}
