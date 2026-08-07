package com.gastraap.identidad;

import org.springframework.boot.SpringApplication;

public class TestGastraapIdentidadApplication {

  public static void main(String[] args) {
    SpringApplication.from(GastraapIdentidadApplication::main)
        .with(TestcontainersConfiguration.class)
        .run(args);
  }
}
