package org.skillsmart.veholder_tg_bot.repository;

import org.skillsmart.veholder_tg_bot.entity.TelegramUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TelegramUserRepository extends JpaRepository<TelegramUser, Long> {

    Optional<TelegramUser> findByChatId(Long chatId);

    List<TelegramUser> findByUsername(String username);

    List<TelegramUser> findByIsActiveTrue();

    boolean existsByChatIdAndUsername(Long chatId, String username);

    Optional<TelegramUser> findByChatIdAndUsername(Long chatId, String username);
}
