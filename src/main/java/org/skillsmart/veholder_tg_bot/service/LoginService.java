package org.skillsmart.veholder_tg_bot.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.http.HttpStatus;
import org.skillsmart.veholder_tg_bot.repository.TelegramUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.ConnectException;
import java.net.http.HttpResponse;
import java.nio.file.AccessDeniedException;
import java.util.HashMap;
import java.util.Map;

@Service
public class LoginService {

    @Autowired
    private HttpClientService httpService;
    private final ObjectMapper objectMapper = new ObjectMapper();


    private String userName;
    private String password;
    private String token;

    public String login(String name, String password) throws IOException, InterruptedException {
        String result;
        Map<String, Object> body = new HashMap<>();
        body.put("username", name);
        body.put("password", password);
        String url = "http://localhost:8080/api/auth/login";
        this.token = null;
        this.userName = name;
        this.password = password;
        try {
            HttpResponse<String> response = httpService.post(url, body);
            if (response.statusCode() == HttpStatus.SC_FORBIDDEN) {
                System.out.println("Ошибка авторизации1");
                throw new AccessDeniedException("Ошибка авторизации");
            }
            this.token = getTokenFromBody(response.body());
            result = "Авторизация успешна";
        } catch (AccessDeniedException e) {
            this.userName = null;
            this.password = null;
            //throw new AccessDeniedException(e.getMessage());
            System.out.println("catch (AccessDeniedException e)");
            result = "Ошибка авторизации";
        } catch (ConnectException e) {
            result = "Не удалось присоединиться к системе. Возможно программа не запущена.";
        } catch (Exception e) {
            System.out.println("catch (Exception e) ");
            e.printStackTrace();
            result = e.getMessage();
        }
        return result;
    }

    private String getTokenFromBody(String body) throws JsonProcessingException {
        Map<String, String> response = objectMapper.readValue(body, HashMap.class);
        System.out.println("response= " + response);
        System.out.println("token= " + response.get("token"));
        return response.get("token");
    }

    public String refreshToken() throws IOException, InterruptedException {
        // сюда приходим, если получили 403
        login(this.userName, this.password);
        return this.token;
    }

    public String getLoggedUser() {
        return this.userName;
    }

    public String getToken() {
        return this.token;
    }
}
