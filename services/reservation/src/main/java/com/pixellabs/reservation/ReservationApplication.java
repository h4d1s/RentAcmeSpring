package com.pixellabs.reservation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@ComponentScan(basePackages = {
	"com.pixellabs.reservation",
	"com.pixellabs.libs.messaging",
})
@EnableJpaRepositories(basePackages = {
	"com.pixellabs.reservation",
	"com.pixellabs.libs.messaging"
})
@EntityScan(basePackages = {
	"com.pixellabs.reservation",
	"com.pixellabs.libs.messaging"
})
@EnableScheduling
@ConfigurationPropertiesScan
@SpringBootApplication
public class ReservationApplication {

	public static void main(String[] args) {
		SpringApplication.run(ReservationApplication.class, args);
	}

}
