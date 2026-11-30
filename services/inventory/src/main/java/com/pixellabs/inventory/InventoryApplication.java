package com.pixellabs.inventory;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@ComponentScan(basePackages = {
	"com.pixellabs.inventory",
	"com.pixellabs.libs.messaging",
})
@EnableJpaRepositories(basePackages = {
	"com.pixellabs.inventory",
	"com.pixellabs.libs.messaging"
})
@EntityScan(basePackages = {
	"com.pixellabs.inventory",
	"com.pixellabs.libs.messaging"
})
@ConfigurationPropertiesScan
@EnableScheduling
@SpringBootApplication
public class InventoryApplication {

	public static void main(String[] args) {
		SpringApplication.run(InventoryApplication.class, args);
	}
	
}
