package com.gastraap.identidad.infrastructure.configuration;

import java.util.TimeZone;

public final class ConfiguracionZonaHoraria {

  public static final String IDENTIFICADOR = "America/Argentina/Buenos_Aires";

  private ConfiguracionZonaHoraria() {}

  public static void aplicar() {
    TimeZone.setDefault(TimeZone.getTimeZone(IDENTIFICADOR));
  }
}
