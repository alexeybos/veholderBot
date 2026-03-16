package org.skillsmart.veholder_tg_bot.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "statistics")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StatisticRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="entity_name")
    private String entityName;

    @Column(name = "action")
    private String action;

    @Column(name = "registered_at")
    private LocalDateTime registeredAt;

}
