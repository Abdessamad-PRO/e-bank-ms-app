package com.monprojet.creditservice.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class LienTelegram {
    @Id
    private String chatId;
    private String clientId;     // identite E-Bank verifiee
    private String clientNom;
}
