package com.monprojet.creditservice.repository;

import com.monprojet.creditservice.entities.DemandeCredit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface DemandeRepository extends JpaRepository<DemandeCredit, String> {
    List<DemandeCredit> findByClientIdOrderByDateDepotDesc(String clientId);
    List<DemandeCredit> findAllByOrderByDateDepotDesc();
    List<DemandeCredit> findByDateDepotGreaterThanEqualAndDateDepotLessThan(Instant debut, Instant fin);
}
