package com.monprojet.creditservice.dto;

import jakarta.validation.constraints.*;

public record DecisionRequest(
        @NotNull Boolean acceptee,
        @NotBlank @Size(max = 250) String motif) {
}
