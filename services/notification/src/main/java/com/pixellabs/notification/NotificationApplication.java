package com.pixellabs.notification;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@ConfigurationPropertiesScan
@EnableJpaRepositories(basePackages = {
	"com.pixellabs.notification",
	"com.pixellabs.libs.messaging"
})
@EntityScan(basePackages = {
	"com.pixellabs.notification",
	"com.pixellabs.libs.messaging"
})
@ComponentScan(basePackages = {
	"com.pixellabs.notification",
	"com.pixellabs.libs.messaging",
	"com.pixellabs.libs.security.grpc",
	"com.pixellabs.libs.user.grpc",
	"com.pixellabs.libs.reservation.grpc"
})
@EnableScheduling
@SpringBootApplication
public class NotificationApplication {

	public static void main(String[] args) {
		SpringApplication.run(NotificationApplication.class, args);
	}

}
