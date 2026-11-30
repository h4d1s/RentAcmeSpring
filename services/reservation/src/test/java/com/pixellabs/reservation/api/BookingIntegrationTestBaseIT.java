package com.pixellabs.reservation.api;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.rabbitmq.RabbitMQContainer;
import org.testcontainers.utility.DockerImageName;

@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestSecurityConfig.class)
public abstract class BookingIntegrationTestBaseIT {
    @Container
    protected static final PostgreSQLContainer<?> postgres =
        new PostgreSQLContainer<>(DockerImageName.parse("postgres:18-alpine"))
            .withDatabaseName("reservation_test_db")
            .withUsername("rent-acme")
            .withPassword("Passw0rd!");

    @Container
    protected static final GenericContainer<?> redis =
        new GenericContainer<>(DockerImageName.parse("redis:8-alpine"))
            .withExposedPorts(6379);

    @Container
    static RabbitMQContainer rabbitmq =
        new RabbitMQContainer(DockerImageName.parse("rabbitmq:4-management-alpine"))
            .withExposedPorts(5672);

    @Container
    protected static final GenericContainer<?> temporal =
        new GenericContainer<>(DockerImageName.parse("temporalio/temporal:latest"))
            .withCommand("server", "start-dev", "--ip", "0.0.0.0")
            .withExposedPorts(7233);

    @DynamicPropertySource
    static void overrideProperties(DynamicPropertyRegistry registry) {
        // PostgreSQL
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);

        // Redis
        registry.add("spring.data.redis.host", redis::getHost);
        registry.add("spring.data.redis.port",
            () -> redis.getMappedPort(6379));
        registry.add("spring.data.redis.password", () -> "");

        // RabbitMQ
        registry.add("spring.rabbitmq.host", rabbitmq::getHost);
        registry.add("spring.rabbitmq.port",
            () -> rabbitmq.getMappedPort(5672));
        registry.add("spring.rabbitmq.username", rabbitmq::getAdminUsername);
        registry.add("spring.rabbitmq.password", rabbitmq::getAdminPassword);

        // Temporal
        registry.add(
            "temporal.connection.target",
            () -> temporal.getHost() + ":" + temporal.getMappedPort(7233)
        );
        registry.add("temporal.namespace", () -> "default");
    }
}