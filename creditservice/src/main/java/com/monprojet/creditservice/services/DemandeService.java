package com.monprojet.creditservice.services;

import com.monprojet.creditservice.dto.*;
import com.monprojet.creditservice.entities.*;
import com.monprojet.creditservice.events.CreditEvent;
import com.monprojet.creditservice.repository.DemandeRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.*;
import java.util.List;

@Service
@Transactional
public class DemandeService {

    private final DemandeRepository repository;

    private final ApplicationEventPublisher events;

    public DemandeService(DemandeRepository repository, ApplicationEventPublisher events) {
        this.repository = repository;
        this.events = events;
    }

    public DemandeCredit deposer(String clientId, String clientNom, DepotRequest request, Canal canal) {
        DemandeCredit demande = repository.save(new DemandeCredit(
                clientId, clientNom, request.montant(), request.dureeMois(), canal));
        events.publishEvent(CreditEvent.depot(demande));
        return demande;
    }

    public List<DemandeCredit> mesDemandes(String clientId) {
        return repository.findByClientIdOrderByDateDepotDesc(clientId);
    }

    public List<DemandeCredit> toutes() {
        return repository.findAllByOrderByDateDepotDesc();
    }

    public DemandeCredit consulter(String reference, String userId, boolean conseiller) {
        DemandeCredit demande = trouver(reference);
        if (!conseiller && !demande.getClientId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return demande;
    }

    public DemandeCredit decider(String reference, DecisionRequest request) {
        DemandeCredit demande = trouver(reference);
        if (demande.getStatut() != Statut.EN_ATTENTE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Demande deja traitee");
        }
        demande.decider(request.acceptee() ? Statut.ACCEPTEE : Statut.REFUSEE, request.motif());
        events.publishEvent(CreditEvent.decision(demande));
        return demande;
    }

    // Filtre sur la periode de depot (dates incluses, facultatives)
    public TableauDeBord tableauDeBord(LocalDate du, LocalDate au) {
        ZoneId zone = ZoneId.systemDefault();
        Instant debut = (du == null ? LocalDate.of(2000, 1, 1) : du).atStartOfDay(zone).toInstant();
        Instant fin = (au == null ? LocalDate.now() : au).plusDays(1).atStartOfDay(zone).toInstant();
        List<DemandeCredit> demandes =
                repository.findByDateDepotGreaterThanEqualAndDateDepotLessThan(debut, fin);

        double delai = demandes.stream()
                .filter(d -> d.getDateDecision() != null)
                .mapToLong(d -> Duration.between(d.getDateDepot(), d.getDateDecision()).toSeconds())
                .average().orElse(0);

        return new TableauDeBord(
                compter(demandes, Statut.EN_ATTENTE),
                compter(demandes, Statut.ACCEPTEE),
                compter(demandes, Statut.REFUSEE),
                delai);
    }

    private long compter(List<DemandeCredit> demandes, Statut statut) {
        return demandes.stream().filter(d -> d.getStatut() == statut).count();
    }

    private DemandeCredit trouver(String reference) {
        return repository.findById(reference)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
