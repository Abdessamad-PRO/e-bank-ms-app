package com.monprojet.creditservice.repository;

import com.monprojet.creditservice.entities.LienTelegram;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LienTelegramRepository extends JpaRepository<LienTelegram, String> {
    void deleteByClientIdAndChatIdLike(String clientId, String modele);
    void deleteByClientIdAndChatIdNotLike(String clientId, String modele);
}
