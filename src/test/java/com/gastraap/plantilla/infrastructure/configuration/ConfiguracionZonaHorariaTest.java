package com.gastraap.plantilla.infrastructure.configuration;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.TimeZone;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ConfiguracionZonaHorariaTest {

  private TimeZone zonaHorariaOriginal;

  @BeforeEach
  void guardarZonaHorariaOriginal() {
    zonaHorariaOriginal = TimeZone.getDefault();
    TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
  }

  @AfterEach
  void restaurarZonaHorariaOriginal() {
    TimeZone.setDefault(zonaHorariaOriginal);
  }

  @Test
  void debeAplicarLaZonaHorariaDeArgentina() {
    ConfiguracionZonaHoraria.aplicar();

    assertThat(TimeZone.getDefault().getID()).isEqualTo(ConfiguracionZonaHoraria.IDENTIFICADOR);
  }
}
