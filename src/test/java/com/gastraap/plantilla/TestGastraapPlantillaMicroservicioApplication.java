package com.gastraap.plantilla;

import org.springframework.boot.SpringApplication;

public class TestGastraapPlantillaMicroservicioApplication {

  public static void main(String[] args) {
    SpringApplication.from(GastraapPlantillaMicroservicioApplication::main)
        .with(TestcontainersConfiguration.class)
        .run(args);
  }
}
