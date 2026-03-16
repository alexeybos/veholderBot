package org.skillsmart.veholder_tg_bot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;

@SpringBootApplication
@EnableKafka
public class
VeholderTgBotApplication {

	public static void main(String[] args) {

		SpringApplication.run(VeholderTgBotApplication.class, args);

	}

}
