package org.skillsmart.veholder_tg_bot.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.skillsmart.veholder_tg_bot.VeholderBot;
import org.skillsmart.veholder_tg_bot.entity.TelegramUser;
import org.skillsmart.veholder_tg_bot.repository.TelegramUserRepository;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class TelegramService {

    private final TelegramUserRepository telegramUserRepository;
    @Lazy
    private final VeholderBot telegramBot;
    //private final MessageSender messageSender;

    public void sendNotification(String username, String message) {
        List<TelegramUser> users = telegramUserRepository.findByUsername(username);

        if (users.isEmpty()) {
            log.warn("No active Telegram users found for managerId: {}", username);
            return;
        }

        users.stream()
                .filter(TelegramUser::getIsActive)
                .forEach(user -> {
                    try {
                        SendMessage sendMessage = SendMessage.builder()
                                .chatId(user.getChatId().toString())
                                .text(message)
                                .parseMode("HTML")
                                .build();

                        telegramBot.execute(sendMessage);
                        //messageSender.sendMessage(user.getChatId(), message);
                        log.info("Notification sent to manager {} (chatId: {})",
                                username, user.getChatId());

                    } catch (TelegramApiException e) {
                        log.error("Failed to send notification to chatId: {}",
                                user.getChatId(), e);
                    }
                });
    }

    public void registerUser(Long chatId, String username) {
        TelegramUser user = telegramUserRepository.findByChatId(chatId)
                .orElse(new TelegramUser());

        user.setChatId(chatId);
        user.setUsername(username);
        user.setIsActive(true);

        telegramUserRepository.save(user);
        log.info("Registered Telegram user: chatId={}, manager={}", chatId, username);
    }

    public boolean isUserRegistered(Long chatId, String username) {
        return telegramUserRepository.existsByChatIdAndUsername(chatId, username);
    }

    public void deactivateUser(Long chatId) {
        telegramUserRepository.findByChatId(chatId)
                .ifPresent(user -> {
                    user.setIsActive(false);
                    telegramUserRepository.save(user);
                    log.info("Deactivated user with chatId: {}", chatId);
                });
    }
}
