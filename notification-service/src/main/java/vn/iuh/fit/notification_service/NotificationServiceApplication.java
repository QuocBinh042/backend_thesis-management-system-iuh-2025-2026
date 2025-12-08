package vn.iuh.fit.notification_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.scheduling.annotation.EnableScheduling;

import vn.iuh.fit.notification_service.config.NotificationMailProperties;
import vn.iuh.fit.notification_service.config.ThesisReminderProperties;

@SpringBootApplication
@EnableConfigurationProperties({
		NotificationMailProperties.class,
		ThesisReminderProperties.class
})
@EnableKafka
@EnableScheduling
public class NotificationServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(NotificationServiceApplication.class, args);
	}

}
