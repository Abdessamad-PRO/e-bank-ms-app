package com.monprojet.creditservice.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class CodeLiaison {
    @Id
    private String code;
    private String clientId;
    private String clientNom;
    private Instant expiration;
}
