package com.gastraap.plantilla;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

@TestConfiguration(proxyBeanMethods = false)
class TestcontainersConfiguration {

  private static final DockerImageName POSTGRES_IMAGE = DockerImageName.parse("postgres:17");

  @Bean
  @ServiceConnection
  PostgreSQLContainer<?> postgresqlContainer() {
    return new PostgreSQLContainer<>(POSTGRES_IMAGE)
        .withDatabaseName("gastraap_test")
        .withUsername("gastraap")
        .withPassword("password");
  }
}
