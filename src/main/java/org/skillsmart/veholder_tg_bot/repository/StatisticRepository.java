package org.skillsmart.veholder_tg_bot.repository;

import org.skillsmart.veholder_tg_bot.entity.StatisticRecord;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StatisticRepository extends JpaRepository<StatisticRecord, Long> {
}
