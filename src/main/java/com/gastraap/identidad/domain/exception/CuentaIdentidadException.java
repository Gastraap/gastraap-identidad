package com.gastraap.identidad.domain.exception;

/** Representa las excepciones relacionadas con CuentaIdentidad en el sistema. */
public class CuentaIdentidadException extends RuntimeException {
  /** Serializacion de version de la excepcion. */
  private static final long serialVersionUID = 0L;

  public CuentaIdentidadException(String message) {
    super(message);
  }
}
