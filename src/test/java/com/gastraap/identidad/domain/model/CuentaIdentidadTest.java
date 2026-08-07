package com.gastraap.identidad.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.gastraap.identidad.domain.enums.EstadoIdentidad;
import com.gastraap.identidad.domain.enums.ReconciliationStatus;
import com.gastraap.identidad.domain.exception.CuentaIdentidadException;
import com.gastraap.identidad.domain.objetcvalue.NombreUsuario;
import java.time.Instant;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/** Pruebas unitarias del agregado CuentaIdentidad. */
class CuentaIdentidadTest {

  private static final UUID IDENTITY_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");

  private static final UUID ACTOR_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");

  private static final Instant CREADA_EN = Instant.parse("2026-01-01T10:00:00Z");

  private static final Instant OPERACION_EN = Instant.parse("2026-01-02T10:00:00Z");

  private static final String MOTIVO = "Operacion administrativa";

  private static final String KEYCLOAK_USER_ID = "keycloak-user-123";

  @Test
  void debeCrearCuentaPendienteDeAprovisionamiento() {
    CuentaIdentidad cuenta = crearCuenta();

    assertThat(cuenta.getIdentityId()).isEqualTo(IDENTITY_ID);
    assertThat(cuenta.getEstadoIdentidad()).isEqualTo(EstadoIdentidad.PENDIENTE_APROVISIONAMIENTO);
    assertThat(cuenta.getKeycloakUserId()).isNull();
    assertThat(cuenta.getVersion()).isZero();
    assertThat(cuenta.getCreadaEn()).isEqualTo(CREADA_EN);
    assertThat(cuenta.getActualizadaEn()).isNull();
    assertThat(cuenta.getDesactivadaEn()).isNull();
    assertThat(cuenta.getUltimoActorId()).isEqualTo(ACTOR_ID);
    assertThat(cuenta.getUltimoMotivo()).isEqualTo(MOTIVO);
    assertThat(cuenta.getReconciliationStatus()).isEqualTo(ReconciliationStatus.SINCRONIZADA);
    assertThat(cuenta.getLastReconciledAt()).isNull();
  }

  @Test
  void debeCompletarAprovisionamiento() {
    CuentaIdentidad cuenta = crearCuenta();

    cuenta.completarAprovisionamiento(KEYCLOAK_USER_ID, ACTOR_ID, MOTIVO, OPERACION_EN);

    assertThat(cuenta.getEstadoIdentidad()).isEqualTo(EstadoIdentidad.ACTIVA);
    assertThat(cuenta.getKeycloakUserId()).isEqualTo(KEYCLOAK_USER_ID);
    assertThat(cuenta.getActualizadaEn()).isEqualTo(OPERACION_EN);
    assertThat(cuenta.getVersion()).isEqualTo(1L);
  }

  @Test
  void debeBloquearCuentaActiva() {
    CuentaIdentidad cuenta = crearCuentaActiva();

    cuenta.bloquear(ACTOR_ID, MOTIVO, OPERACION_EN);

    assertThat(cuenta.getEstadoIdentidad()).isEqualTo(EstadoIdentidad.BLOQUEADA_ADMIN);
    assertThat(cuenta.getDesactivadaEn()).isNull();
    assertThat(cuenta.getVersion()).isEqualTo(2L);
  }

  @Test
  void debeReactivarCuentaBloqueada() {
    CuentaIdentidad cuenta = crearCuentaActiva();

    cuenta.bloquear(ACTOR_ID, MOTIVO, OPERACION_EN);

    Instant reactivadaEn = Instant.parse("2026-01-03T10:00:00Z");

    cuenta.reactivar(ACTOR_ID, "Reactivacion administrativa", reactivadaEn);

    assertThat(cuenta.getEstadoIdentidad()).isEqualTo(EstadoIdentidad.ACTIVA);
    assertThat(cuenta.getActualizadaEn()).isEqualTo(reactivadaEn);
    assertThat(cuenta.getVersion()).isEqualTo(3L);
  }

  @Test
  void debeDesactivarCuentaActiva() {
    CuentaIdentidad cuenta = crearCuentaActiva();

    cuenta.desactivar(ACTOR_ID, MOTIVO, OPERACION_EN);

    assertThat(cuenta.getEstadoIdentidad()).isEqualTo(EstadoIdentidad.DESACTIVADA);
    assertThat(cuenta.getDesactivadaEn()).isEqualTo(OPERACION_EN);
    assertThat(cuenta.getActualizadaEn()).isEqualTo(OPERACION_EN);
    assertThat(cuenta.getVersion()).isEqualTo(2L);
  }

  @ParameterizedTest
  @MethodSource("estadosInvalidosParaBloquear")
  void noDebeBloquearDesdeEstadoInvalido(EstadoIdentidad estado) {

    CuentaIdentidad cuenta = reconstruirEnEstado(estado);

    assertThatThrownBy(() -> cuenta.bloquear(ACTOR_ID, MOTIVO, OPERACION_EN))
        .isInstanceOf(CuentaIdentidadException.class);
  }

  static Stream<EstadoIdentidad> estadosInvalidosParaBloquear() {
    return Stream.of(
        EstadoIdentidad.PENDIENTE_APROVISIONAMIENTO,
        EstadoIdentidad.BLOQUEADA_ADMIN,
        EstadoIdentidad.DESACTIVADA);
  }

  @ParameterizedTest
  @MethodSource("estadosInvalidosParaDesactivar")
  void noDebeDesactivarDesdeEstadoInvalido(EstadoIdentidad estado) {

    CuentaIdentidad cuenta = reconstruirEnEstado(estado);

    assertThatThrownBy(() -> cuenta.desactivar(ACTOR_ID, MOTIVO, OPERACION_EN))
        .isInstanceOf(CuentaIdentidadException.class);
  }

  static Stream<EstadoIdentidad> estadosInvalidosParaDesactivar() {
    return Stream.of(
        EstadoIdentidad.PENDIENTE_APROVISIONAMIENTO,
        EstadoIdentidad.BLOQUEADA_ADMIN,
        EstadoIdentidad.DESACTIVADA);
  }

  @ParameterizedTest
  @MethodSource("trazabilidadInvalida")
  void debeRechazarTrazabilidadInvalida(UUID actorId, String motivo) {

    CuentaIdentidad cuenta = crearCuentaActiva();

    assertThatThrownBy(() -> cuenta.bloquear(actorId, motivo, OPERACION_EN))
        .isInstanceOf(CuentaIdentidadException.class);
  }

  static Stream<Arguments> trazabilidadInvalida() {
    return Stream.of(
        Arguments.of(null, MOTIVO),
        Arguments.of(ACTOR_ID, null),
        Arguments.of(ACTOR_ID, ""),
        Arguments.of(ACTOR_ID, "   "));
  }

  @Test
  void noDebeAsignarKeycloakUserIdDosVeces() {
    CuentaIdentidad cuenta = crearCuentaActiva();

    assertThatThrownBy(
            () ->
                cuenta.completarAprovisionamiento(
                    "otro-keycloak-id", ACTOR_ID, MOTIVO, OPERACION_EN))
        .isInstanceOf(CuentaIdentidadException.class);
  }

  @ParameterizedTest
  @MethodSource("keycloakIdsInvalidos")
  void debeRechazarKeycloakUserIdInvalido(String keycloakUserId) {

    CuentaIdentidad cuenta = crearCuenta();

    assertThatThrownBy(
            () -> cuenta.completarAprovisionamiento(keycloakUserId, ACTOR_ID, MOTIVO, OPERACION_EN))
        .isInstanceOf(CuentaIdentidadException.class);
  }

  static Stream<String> keycloakIdsInvalidos() {
    return Stream.of(null, "", "   ");
  }

  @Test
  void debeMarcarPendienteReconciliacion() {
    CuentaIdentidad cuenta = crearCuentaActiva();

    long versionAnterior = cuenta.getVersion();

    cuenta.marcarPendienteReconciliacion(OPERACION_EN);

    assertThat(cuenta.getReconciliationStatus())
        .isEqualTo(ReconciliationStatus.PENDIENTE_RECONCILIACION);
    assertThat(cuenta.getActualizadaEn()).isEqualTo(OPERACION_EN);
    assertThat(cuenta.getVersion()).isEqualTo(versionAnterior + 1);
  }

  @Test
  void debeMarcarCuentaReconciliada() {
    CuentaIdentidad cuenta = crearCuentaActiva();

    cuenta.marcarPendienteReconciliacion(OPERACION_EN);

    Instant reconciliadaEn = Instant.parse("2026-01-03T10:00:00Z");

    cuenta.marcarReconciliada(reconciliadaEn);

    assertThat(cuenta.getReconciliationStatus()).isEqualTo(ReconciliationStatus.SINCRONIZADA);
    assertThat(cuenta.getLastReconciledAt()).isEqualTo(reconciliadaEn);
    assertThat(cuenta.getActualizadaEn()).isEqualTo(reconciliadaEn);
  }

  @Test
  void noDebeReconciliarSiNoEstaPendiente() {
    CuentaIdentidad cuenta = crearCuentaActiva();

    assertThatThrownBy(() -> cuenta.marcarReconciliada(OPERACION_EN))
        .isInstanceOf(CuentaIdentidadException.class);
  }

  private static CuentaIdentidad crearCuenta() {
    return CuentaIdentidad.crear(
        IDENTITY_ID, NombreUsuario.crear("usuario.test"), ACTOR_ID, MOTIVO, CREADA_EN);
  }

  private static CuentaIdentidad crearCuentaActiva() {
    CuentaIdentidad cuenta = crearCuenta();

    cuenta.completarAprovisionamiento(KEYCLOAK_USER_ID, ACTOR_ID, MOTIVO, OPERACION_EN);

    return cuenta;
  }

  private static CuentaIdentidad reconstruirEnEstado(EstadoIdentidad estado) {

    String keycloakUserId =
        estado == EstadoIdentidad.PENDIENTE_APROVISIONAMIENTO ? null : KEYCLOAK_USER_ID;

    return CuentaIdentidad.reconstruir(
        IDENTITY_ID,
        NombreUsuario.crear("usuario.test"),
        estado,
        keycloakUserId,
        10L,
        CREADA_EN,
        OPERACION_EN,
        estado == EstadoIdentidad.DESACTIVADA ? OPERACION_EN : null,
        MOTIVO,
        ACTOR_ID,
        ReconciliationStatus.SINCRONIZADA,
        null);
  }
}
