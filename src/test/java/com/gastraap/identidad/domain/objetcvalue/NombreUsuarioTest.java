package com.gastraap.identidad.domain.objetcvalue;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.gastraap.identidad.domain.exception.NombreUsuarioException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

/** Pruebas unitarias del Value Object NombreUsuario. */
class NombreUsuarioTest {

  @ParameterizedTest
  @ValueSource(strings = {"USUARIO.TEST", "Usuario.Test", " usuario.test ", "  USUARIO.TEST  "})
  void debeNormalizarNombreUsuario(String entrada) {
    NombreUsuario nombreUsuario = NombreUsuario.crear(entrada);

    assertThat(nombreUsuario.getValor()).isEqualTo("usuario.test");
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {" ", "   "})
  void debeRechazarNombreUsuarioNuloOVacio(String entrada) {
    assertThatThrownBy(() -> NombreUsuario.crear(entrada))
        .isInstanceOf(NombreUsuarioException.class);
  }

  @Test
  void nombresNormalizadosIgualesDebenSerIguales() {
    NombreUsuario uno = NombreUsuario.crear("Usuario.Test");
    NombreUsuario dos = NombreUsuario.crear(" usuario.test ");

    assertThat(uno).isEqualTo(dos);
    assertThat(uno.hashCode()).isEqualTo(dos.hashCode());
  }

  @Test
  void nombresDiferentesNoDebenSerIguales() {
    NombreUsuario uno = NombreUsuario.crear("usuario.uno");
    NombreUsuario dos = NombreUsuario.crear("usuario.dos");

    assertThat(uno).isNotEqualTo(dos);
  }
}
