package com.monprojet.creditservice.repository;

import com.monprojet.creditservice.entities.CodeLiaison;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CodeLiaisonRepository extends JpaRepository<CodeLiaison, String> {
}
