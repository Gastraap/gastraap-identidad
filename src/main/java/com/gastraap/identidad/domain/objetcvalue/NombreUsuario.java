package com.gastraap.identidad.domain.objetcvalue;

import com.gastraap.identidad.domain.exception.NombreUsuarioException;
import java.util.Objects;

/** Representa un nombre de usuario normalizado dentro del dominio de identidad. */
public class NombreUsuario {

  private final String valor;

  private NombreUsuario(String valor) {
    this.valor = valor;
  }

  public static NombreUsuario crear(String nombre) {
    if (nombre == null || nombre.isBlank()) {
      throw new NombreUsuarioException("El nombre de usuario no puede estar vacío");
    }

    String normalizado = nombre.trim().toLowerCase();
    return new NombreUsuario(normalizado);
  }

  public String getValor() {
    return valor;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }

    if (!(o instanceof NombreUsuario that)) {
      return false;
    }

    return Objects.equals(valor, that.valor);
  }

  @Override
  public int hashCode() {
    return Objects.hash(valor);
  }
}
