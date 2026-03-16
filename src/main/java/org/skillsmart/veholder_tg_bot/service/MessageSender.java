package org.skillsmart.veholder_tg_bot.service;

import org.skillsmart.veholder_tg_bot.VeholderBot;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

//@Component
public class MessageSender {

    private final VeholderBot bot;

    public MessageSender(VeholderBot bot) {
        this.bot = bot;
    }

    public void sendMessage(Long chatId, String text) throws TelegramApiException {
        SendMessage sendMessage = SendMessage.builder()
                .chatId(chatId.toString())
                .text(text)
                .parseMode("HTML")
                .build();

        bot.execute(sendMessage);
    }
}
