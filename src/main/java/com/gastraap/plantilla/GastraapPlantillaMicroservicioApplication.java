package com.gastraap.plantilla;

import com.gastraap.plantilla.infrastructure.configuration.ConfiguracionZonaHoraria;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class GastraapPlantillaMicroservicioApplication {

  public static void main(String[] args) {
    ConfiguracionZonaHoraria.aplicar();
    SpringApplication.run(GastraapPlantillaMicroservicioApplication.class, args);
  }
}
