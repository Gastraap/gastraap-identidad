package com.gastraap.identidad;

import com.gastraap.identidad.infrastructure.configuration.ConfiguracionZonaHoraria;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class GastraapIdentidadApplication {

  public static void main(String[] args) {
    ConfiguracionZonaHoraria.aplicar();
    SpringApplication.run(GastraapIdentidadApplication.class, args);
  }
}
