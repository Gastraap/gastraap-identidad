package com.gastraap.plantilla;

import static org.assertj.core.api.Assertions.assertThat;

import com.gastraap.plantilla.infrastructure.configuration.ConfiguracionZonaHoraria;
import java.sql.SQLException;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;

@ActiveProfiles("test")
@ContextConfiguration(
    initializers = GastraapPlantillaMicroservicioApplicationTests.TimeZoneInitializer.class)
@Import(TestcontainersConfiguration.class)
@SpringBootTest
class GastraapPlantillaMicroservicioApplicationTests {

  @Autowired private ApplicationContext applicationContext;

  @Autowired private DataSource dataSource;

  @Test
  void debeCargarElContextoDeSpring() {
    assertThat(applicationContext).isNotNull();
  }

  @Test
  void debeConectarseAPostgreSqlMedianteTestcontainers() throws SQLException {
    try (var connection = dataSource.getConnection()) {
      assertThat(connection.isValid(2)).isTrue();
      assertThat(connection.getMetaData().getDatabaseProductName()).isEqualTo("PostgreSQL");
      assertThat(connection.getMetaData().getDatabaseMajorVersion()).isEqualTo(17);
    }
  }

  static final class TimeZoneInitializer
      implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    @Override
    public void initialize(ConfigurableApplicationContext applicationContext) {
      ConfiguracionZonaHoraria.aplicar();
    }
  }
}
