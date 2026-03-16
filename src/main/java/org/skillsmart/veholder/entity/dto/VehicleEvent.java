package org.skillsmart.veholder.entity.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VehicleEvent {
    public enum EventType {
        VEHICLE_CREATED,
        VEHICLE_UPDATED
    }

    private EventType eventType;
    private Long vehicleId;
    private Long enterpriseId;
    //private Long managerId;
    private String username;
    private String vehicleName;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime eventTime;

    private Map<String, Object> changes; // For updates
}
