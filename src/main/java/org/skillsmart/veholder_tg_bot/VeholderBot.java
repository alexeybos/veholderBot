package org.skillsmart.veholder_tg_bot;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.skillsmart.veholder_tg_bot.config.BotConfig;
import org.skillsmart.veholder_tg_bot.service.LoginService;
import org.skillsmart.veholder_tg_bot.service.MileageService;
import org.skillsmart.veholder_tg_bot.service.TelegramService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

import javax.net.ssl.*;
import java.io.IOException;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class VeholderBot extends TelegramLongPollingBot {

    @Autowired
    private LoginService loginService;
    @Lazy
    @Autowired
    private TelegramService telegramService;
    @Autowired
    private MileageService mileageService;

    private final String botUsername;
    //private final String botToken;
    private final BotConfig botConfig;

    private Map<Long, Boolean> waitingForLogin = new HashMap<>();
    private Map<Long, Boolean> waitingForVehicleMilage = new HashMap<>();
    private Map<Long, Boolean> waitingForEnterpriseMilage = new HashMap<>();

    public VeholderBot(BotConfig botConfig) {
        super(botConfig.getToken());
        this.botUsername = botConfig.getBotName();
        //this.botToken = botConfig.getToken();
        this.botConfig = botConfig;
    }

    @Override
    public void onUpdateReceived(Update update) {
        // We check if the update has a message and the message has text
        if (update.hasMessage() && update.getMessage().hasText()) {
            // Set variables
            String message = update.getMessage().getText();
            long chatId = update.getMessage().getChatId();

            if (checkWaitingForLogin(chatId)) {
                waitingForLogin.put(chatId, false);
                List<String> argsForLogin = getArgsOfTwo(message);
                if (argsForLogin == null) {
                    sendMessage(chatId, "Некорректные параметры команды");
                    return;
                }
                String loginResult;
                try {
                    loginResult = loginService.login(argsForLogin.getFirst(), argsForLogin.getLast());
                    if (loginResult == "Авторизация успешна") {
                        telegramService.registerUser(chatId, argsForLogin.getFirst());
                    }
                } catch (IOException | InterruptedException e) {
                    loginResult = e.getMessage();
                }
                sendMessage(chatId, loginResult);
            } else if (checkWaitingVMileageCommand(chatId)) {
                waitingForVehicleMilage.put(chatId, false);
                applyVMileageCommand(chatId, message);
            } else if (checkWaitingEMileageCommand(chatId)) {
                waitingForEnterpriseMilage.put(chatId, false);
                applyEMileageCommand(chatId, message);
            } else {
                if (message.equals("/login")) {
                    waitingForLogin.put(chatId, true);
                    sendMessage(chatId, "Введите логин/пароль");
                } else if (message.equals("/v-mileage")) {
                    waitingForVehicleMilage.put(chatId, true);
                    sendMessage(chatId, "Введите id машины/дату (dd.mm.yyyy или mm.yyyy)");
                } else if (message.equals("/e-mileage")) {
                    waitingForEnterpriseMilage.put(chatId, true);
                    sendMessage(chatId, "Введите id предприятия/дату (dd.mm.yyyy или mm.yyyy)");
                } else if (message.equals("/current")) {
                    String loggedUser = loginService.getLoggedUser();
                    sendMessage(chatId, loggedUser == null ? "В систему пока никто не вошел." : "В системе работает менеджер " + loggedUser );
                } else if (message.equals("/logout")) {
                    telegramService.deactivateUser(chatId);
                    sendMessage(chatId, "Вы вышли из системы");
                } else {
                    sendMessage(chatId, "Неизвестная команда. Чтобы залогиниться, отправьте /login");
                }
            }
        }
    }

    @Override
    public String getBotUsername() {
        return this.botUsername;
    }

    private void sendMessage(long chatId, String text) {
        SendMessage message = new SendMessage();
        message.setChatId(chatId);
        message.setText(text);
        try {
            execute(message);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }

    private boolean checkWaitingForLogin(long chatId) {
        Boolean val = waitingForLogin.get(chatId);
        if (val == null) return false;
        return val;
    }

    private boolean checkWaitingVMileageCommand(long chatId) {
        Boolean val = waitingForVehicleMilage.get(chatId);
        if (val == null) return false;
        return val;
    }

    private boolean checkWaitingEMileageCommand(long chatId) {
        Boolean val = waitingForEnterpriseMilage.get(chatId);
        if (val == null) return false;
        return val;
    }

    private List<String> getArgsOfTwo(String userText) {
        int dPosition = userText.indexOf("/");
        if (dPosition == -1) return null;
        List<String> result = new ArrayList<>(2);
        result.addFirst(userText.substring(0, dPosition));
        result.addLast(userText.substring(dPosition + 1));
        return result;
    }

    private void applyVMileageCommand(long chatId, String message) {
        if (!isLogged()) {
            sendMessage(chatId, "Сначала надо залогиниться!");
            return;
        }
        List<String> argsForLogin = getArgsOfTwo(message);
        if (argsForLogin == null) {
            sendMessage(chatId, "Некорректные параметры команды");
            return;
        }
        try {
            Map<String, Object> vehicleMileage = mileageService.getVehicleMileage(argsForLogin.getFirst(),
                    argsForLogin.getLast(), loginService.getToken());

            Double mileage = (Double) vehicleMileage.get("totalMileage");
            long mileageKm = Math.round(mileage / 1000);
            System.out.println("responseMap= " + vehicleMileage);
            System.out.println("totalMileage= " + mileage);

            sendMessage(chatId, "Пробег для машины с номером \"" + vehicleMileage.get("vehicleRegistrationNumber") + "\" " +
                    "(водитель " + vehicleMileage.get("driverName") + ") за \"" + argsForLogin.getLast() +
                    "\" составляет " + mileageKm + " км");
        } catch (IOException | InterruptedException e) {
            sendMessage(chatId, "Ошибка: " + e.getMessage());
        }
    }

    private void applyEMileageCommand(long chatId, String message) {
        if (!isLogged()) {
            sendMessage(chatId, "Сначала надо залогиниться!");
            return;
        }
        List<String> argsForLogin = getArgsOfTwo(message);
        if (argsForLogin == null) {
            sendMessage(chatId, "Некорректные параметры команды");
            return;
        }
        try {
            Map<String, Object> enterpriseMileage = mileageService.getEnterpriseVehiclesMileage(argsForLogin.getFirst(),
                    argsForLogin.getLast(), loginService.getToken());
            Double mileage = (Double) enterpriseMileage.get("totalMileage");
            long mileageKm = Math.round(mileage / 1000);
            System.out.println("responseMap= " + enterpriseMileage);
            System.out.println("totalMileage= " + mileage);
            sendMessage(chatId, "Пробег для машин предприятия \"" + enterpriseMileage.get("enterpriseName") +
                    "\" за \"" + argsForLogin.getLast() +
                    "\" составляет " + mileageKm + " км");
        } catch (IOException | InterruptedException e) {
            sendMessage(chatId, "Ошибка: " + e.getMessage());
        }
    }

    private boolean isLogged() {
        String loggedUser = loginService.getLoggedUser();
        return loggedUser != null;
    }


}
