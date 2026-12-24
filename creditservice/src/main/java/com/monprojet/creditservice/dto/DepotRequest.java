package com.monprojet.creditservice.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

// Aucun identifiant client ici : il vient uniquement du token
public record DepotRequest(
        @NotNull @DecimalMin("1000") @DecimalMax("1000000") BigDecimal montant,
        @NotNull @Min(6) @Max(360) Integer dureeMois) {
}
