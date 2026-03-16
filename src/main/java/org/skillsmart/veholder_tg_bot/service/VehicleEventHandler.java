package org.skillsmart.veholder_tg_bot.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.skillsmart.veholder.entity.dto.StatisticEvent;
import org.skillsmart.veholder.entity.dto.VehicleEvent;
import org.skillsmart.veholder_tg_bot.entity.StatisticRecord;
import org.skillsmart.veholder_tg_bot.repository.StatisticRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
@Slf4j
public class VehicleEventHandler {

    private final TelegramService telegramService;
    private final StatisticRepository statisticRepository;

    @KafkaListener(
            topics = "${app.kafka.topics.vehicle-events}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void handleVehicleEvent(VehicleEvent event) {
        log.info("Received vehicle event: {}", event);

        try {
            String message = formatNotificationMessage(event);
            telegramService.sendNotification(event.getUsername(), message);
            log.info("Notification processed for managerId: {}", event.getUsername());

        } catch (Exception e) {
            log.error("Error processing vehicle event: {}", e.getMessage(), e);
        }
    }

    private String formatNotificationMessage(VehicleEvent event) {
        StringBuilder builder = new StringBuilder();

        switch (event.getEventType()) {
            case VEHICLE_CREATED:
                builder.append("<b>Новая машина создана</b>\n\n");
                builder.append("<b>Номер:</b> ").append(event.getVehicleName()).append("\n");
                builder.append("<b>ID машины:</b> ").append(event.getVehicleId()).append("\n");
                builder.append("<b>ID предприятия:</b> ").append(event.getEnterpriseId()).append("\n");
                break;

            case VEHICLE_UPDATED:
                builder.append("<b>Машина обновлена</b>\n\n");
                builder.append("<b>Номер:</b> ").append(event.getVehicleName()).append("\n");
                builder.append("<b>ID машины:</b> ").append(event.getVehicleId()).append("\n");
                builder.append("<b>ID предприятия:</b> ").append(event.getEnterpriseId()).append("\n");

                if (event.getChanges() != null && !event.getChanges().isEmpty()) {
                    builder.append("\n<b>Изменения:</b>\n");
                    event.getChanges().forEach((field, change) -> {
                        builder.append(String.format("• %s: %s\n", field, change));
                    });
                }
                break;
        }

        if (event.getEventTime() != null) {
            builder.append("<b>Время события:</b> ")
                    .append(event.getEventTime().format(
                            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")))
                    .append("\n");
        }

        return builder.toString();
    }

    // Новый слушатель для второго топика
    @KafkaListener(
            topics = "${app.kafka.topics.veholder-stats}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumeAnotherEvents(StatisticEvent event) {
        // обработка события из второго топика
        StatisticRecord record = new StatisticRecord();
        record.setAction(event.getEventType());
        record.setEntityName(event.getEntityName());
        record.setRegisteredAt(event.getEventTime());
        statisticRepository.save(record);
        System.out.println("Received another event: " + event);
    }


}
