package org.skillsmart.veholder_tg_bot.config;

import lombok.extern.slf4j.Slf4j;
import org.skillsmart.veholder_tg_bot.VeholderBot;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

import javax.net.ssl.*;
import java.security.cert.X509Certificate;

@Component
@Slf4j
public class BotInitializer {

    private final VeholderBot veholderBot;

    @Autowired
    public BotInitializer(VeholderBot veholderBot) {
        this.veholderBot = veholderBot;
    }

    @EventListener({ContextRefreshedEvent.class})
    public void init() throws TelegramApiException {
        TelegramBotsApi telegramBotsApi = new TelegramBotsApi(DefaultBotSession.class);
        try{
            telegramBotsApi.registerBot(veholderBot);
        } catch (TelegramApiException e){
            e.printStackTrace();
        }
    }

    /*@EventListener({ContextRefreshedEvent.class})
    public void init() {
        try {
            // Просто отключаем SSL проверку и регистрируем бота
            disableSslVerification();

            TelegramBotsApi telegramBotsApi = new TelegramBotsApi(DefaultBotSession.class);
            telegramBotsApi.registerBot(veholderBot);

            log.info("Bot registered successfully!");

        } catch (Exception e) {
            log.error("Failed to register bot", e);

            // Попробуем еще раз с задержкой (иногда помогает)
            try {
                Thread.sleep(5000);
                log.info("Retrying bot registration...");

                TelegramBotsApi telegramBotsApi = new TelegramBotsApi(DefaultBotSession.class);
                telegramBotsApi.registerBot(veholderBot);
                log.info("Bot registered on second attempt!");

            } catch (Exception ex) {
                log.error("Failed to register bot even on second attempt", ex);
            }
        }
    }

    private void disableSslVerification() {
        try {
            // Код отключения SSL проверки из предыдущего примера
            TrustManager[] trustAllCerts = new TrustManager[]{
                    new X509TrustManager() {
                        public X509Certificate[] getAcceptedIssuers() { return null; }
                        public void checkClientTrusted(X509Certificate[] certs, String authType) { }
                        public void checkServerTrusted(X509Certificate[] certs, String authType) { }
                    }
            };

            SSLContext sc = SSLContext.getInstance("TLS");
            sc.init(null, trustAllCerts, new java.security.SecureRandom());
            HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());

            HostnameVerifier allHostsValid = (hostname, session) -> true;
            HttpsURLConnection.setDefaultHostnameVerifier(allHostsValid);

        } catch (Exception e) {
            log.warn("Failed to disable SSL verification, continuing anyway...", e);
        }
    }*/
}
