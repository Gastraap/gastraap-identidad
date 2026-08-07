package com.gastraap.identidad.domain.exception;

/** Representa las excepciones del objeto de valor normalizado que contiene el nombre de usuario. */
public class NombreUsuarioException extends RuntimeException {
  /** Serializacion de version de la excepcion. */
  private static final long serialVersionUID = 0L;

  public NombreUsuarioException(String message) {
    super(message);
  }
}
