package org.skillsmart.veholder_tg_bot.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.http.HttpStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.nio.file.AccessDeniedException;
import java.util.HashMap;
import java.util.Map;

@Service
public class MileageService {

    @Autowired
    private HttpClientService httpService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public Map<String, Object> getVehicleMileage(String vehicleId, String date, String token) throws IOException, InterruptedException {
        String url = "http://localhost:8080/api/mileage/vehicle/" + vehicleId;
        Map<String, Object> body = new HashMap<>();
        body.put("date", date);
        HttpResponse<String> response = httpService.get(url, body, token);
        if (response.statusCode() == HttpStatus.SC_FORBIDDEN) {
            System.out.println("Ошибка авторизации1");
            throw new AccessDeniedException("Ошибка авторизации");
        }
        Map<String, Object> responseMap = objectMapper.readValue(response.body(), HashMap.class);
        /*Double mileage = (Double) responseMap.get("totalMileage");
        long mileageKm = Math.round(mileage / 1000);
        System.out.println("responseMap= " + responseMap);
        System.out.println("totalMileage= " + mileage);
        return String.valueOf(mileageKm);*/
        return responseMap;
    }

    public Map<String, Object> getEnterpriseVehiclesMileage(String enterpriseId, String date, String token) throws IOException, InterruptedException {
        String url = "http://localhost:8080/api/mileage/enterprise/" + enterpriseId;
        Map<String, Object> body = new HashMap<>();
        body.put("date", date);
        HttpResponse<String> response = httpService.get(url, body, token);
        if (response.statusCode() == HttpStatus.SC_FORBIDDEN) {
            System.out.println("Ошибка авторизации1");
            throw new AccessDeniedException("Ошибка авторизации");
        }
        Map<String, Object> responseMap = objectMapper.readValue(response.body(), HashMap.class);
        /*Double mileage = (Double) responseMap.get("totalMileage");
        long mileageKm = Math.round(mileage / 1000);
        System.out.println("responseMap= " + responseMap);
        System.out.println("totalMileage= " + mileage);
        return String.valueOf(mileageKm);*/
        return responseMap;
    }
}
