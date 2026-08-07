package com.gastraap.identidad.domain.model;

import com.gastraap.identidad.domain.enums.EstadoIdentidad;
import com.gastraap.identidad.domain.enums.ReconciliationStatus;
import com.gastraap.identidad.domain.exception.CuentaIdentidadException;
import com.gastraap.identidad.domain.objetcvalue.NombreUsuario;
import java.time.Instant;
import java.util.UUID;

/** Representación de la cuenta encargada de las credenciales en el sistema. */
public class CuentaIdentidad {

  private final UUID identityId;
  private final NombreUsuario nombreUsuario;
  private EstadoIdentidad estadoIdentidad;
  private String keycloakUserId;
  private long version;
  private Instant creadaEn;
  private Instant actualizadaEn;
  private Instant desactivadaEn;
  private String ultimoMotivo;
  private UUID ultimoActorId;
  private ReconciliationStatus reconciliationStatus;
  private Instant lastReconciledAt;

  private CuentaIdentidad(
      UUID identityId,
      NombreUsuario nombreUsuario,
      EstadoIdentidad estadoIdentidad,
      String keycloakUserId,
      long version,
      Instant creadaEn,
      Instant actualizadaEn,
      Instant desactivadaEn,
      String ultimoMotivo,
      UUID ultimoActorId,
      ReconciliationStatus reconciliationStatus,
      Instant lastReconciledAt) {

    this.identityId = identityId;
    this.nombreUsuario = nombreUsuario;
    this.estadoIdentidad = estadoIdentidad;
    this.keycloakUserId = keycloakUserId;
    this.version = version;
    this.creadaEn = creadaEn;
    this.actualizadaEn = actualizadaEn;
    this.desactivadaEn = desactivadaEn;
    this.ultimoMotivo = ultimoMotivo;
    this.ultimoActorId = ultimoActorId;
    this.reconciliationStatus = reconciliationStatus;
    this.lastReconciledAt = lastReconciledAt;
  }

  public static CuentaIdentidad crear(
      UUID identityId,
      NombreUsuario nombreUsuario,
      UUID ultimoActorId,
      String ultimoMotivo,
      Instant creadaEn) {

    return new CuentaIdentidad(
        identityId,
        nombreUsuario,
        EstadoIdentidad.PENDIENTE_APROVISIONAMIENTO,
        null,
        0L,
        creadaEn,
        null,
        null,
        ultimoMotivo,
        ultimoActorId,
        ReconciliationStatus.SINCRONIZADA,
        null);
  }

  public static CuentaIdentidad reconstruir(
      UUID identityId,
      NombreUsuario nombreUsuario,
      EstadoIdentidad estadoIdentidad,
      String keycloakUserId,
      long version,
      Instant creadaEn,
      Instant actualizadaEn,
      Instant desactivadaEn,
      String ultimoMotivo,
      UUID ultimoActorId,
      ReconciliationStatus reconciliationStatus,
      Instant lastReconciledAt) {

    return new CuentaIdentidad(
        identityId,
        nombreUsuario,
        estadoIdentidad,
        keycloakUserId,
        version,
        creadaEn,
        actualizadaEn,
        desactivadaEn,
        ultimoMotivo,
        ultimoActorId,
        reconciliationStatus,
        lastReconciledAt);
  }

  public void completarAprovisionamiento(
      String keycloakUserId, UUID ultimoActorId, String ultimoMotivo, Instant hora) {

    if (this.estadoIdentidad != EstadoIdentidad.PENDIENTE_APROVISIONAMIENTO) {
      throw new CuentaIdentidadException("La cuenta no está pendiente de aprovisionamiento");
    }

    if (this.keycloakUserId != null) {
      throw new CuentaIdentidadException("El keycloakUserId ya fue asignado");
    }

    if (keycloakUserId == null || keycloakUserId.isBlank()) {
      throw new CuentaIdentidadException("El keycloakUserId es obligatorio");
    }

    validarTrazabilidad(ultimoActorId, ultimoMotivo);

    this.keycloakUserId = keycloakUserId;
    this.estadoIdentidad = EstadoIdentidad.ACTIVA;
    this.ultimoActorId = ultimoActorId;
    this.ultimoMotivo = ultimoMotivo;
    this.reconciliationStatus = ReconciliationStatus.SINCRONIZADA;
    this.actualizadaEn = hora;
    this.version += 1;
  }

  public void bloquear(UUID ultimoActorId, String ultimoMotivo, Instant hora) {

    if (this.estadoIdentidad != EstadoIdentidad.ACTIVA) {
      throw new CuentaIdentidadException("Solo una cuenta activa puede bloquearse");
    }

    validarTrazabilidad(ultimoActorId, ultimoMotivo);

    this.estadoIdentidad = EstadoIdentidad.BLOQUEADA_ADMIN;
    this.ultimoActorId = ultimoActorId;
    this.ultimoMotivo = ultimoMotivo;
    this.actualizadaEn = hora;
    this.version += 1;
  }

  public void reactivar(UUID ultimoActorId, String ultimoMotivo, Instant hora) {

    if (this.estadoIdentidad != EstadoIdentidad.BLOQUEADA_ADMIN) {
      throw new CuentaIdentidadException("Solo una cuenta bloqueada puede reactivarse");
    }

    validarTrazabilidad(ultimoActorId, ultimoMotivo);

    this.estadoIdentidad = EstadoIdentidad.ACTIVA;
    this.ultimoActorId = ultimoActorId;
    this.ultimoMotivo = ultimoMotivo;
    this.actualizadaEn = hora;
    this.version += 1;
  }

  public void desactivar(UUID ultimoActorId, String ultimoMotivo, Instant hora) {

    if (this.estadoIdentidad != EstadoIdentidad.ACTIVA) {
      throw new CuentaIdentidadException("Solo una cuenta activa puede desactivarse");
    }

    validarTrazabilidad(ultimoActorId, ultimoMotivo);

    this.estadoIdentidad = EstadoIdentidad.DESACTIVADA;
    this.desactivadaEn = hora;
    this.ultimoActorId = ultimoActorId;
    this.ultimoMotivo = ultimoMotivo;
    this.actualizadaEn = hora;
    this.version += 1;
  }

  public void marcarPendienteReconciliacion(Instant hora) {
    this.reconciliationStatus = ReconciliationStatus.PENDIENTE_RECONCILIACION;

    this.actualizadaEn = hora;
    this.version += 1;
  }

  public void marcarReconciliada(Instant hora) {
    if (this.reconciliationStatus != ReconciliationStatus.PENDIENTE_RECONCILIACION) {
      throw new CuentaIdentidadException("La cuenta no está pendiente de reconciliación");
    }

    this.reconciliationStatus = ReconciliationStatus.SINCRONIZADA;
    this.lastReconciledAt = hora;
    this.actualizadaEn = hora;
    this.version += 1;
  }

  private void validarTrazabilidad(UUID ultimoActorId, String ultimoMotivo) {

    if (ultimoActorId == null) {
      throw new CuentaIdentidadException("El actor es obligatorio");
    }

    if (ultimoMotivo == null || ultimoMotivo.isBlank()) {
      throw new CuentaIdentidadException("El motivo es obligatorio");
    }
  }

  public UUID getIdentityId() {
    return identityId;
  }

  public NombreUsuario getNombreUsuario() {
    return nombreUsuario;
  }

  public EstadoIdentidad getEstadoIdentidad() {
    return estadoIdentidad;
  }

  public String getKeycloakUserId() {
    return keycloakUserId;
  }

  public long getVersion() {
    return version;
  }

  public Instant getCreadaEn() {
    return creadaEn;
  }

  public Instant getActualizadaEn() {
    return actualizadaEn;
  }

  public Instant getDesactivadaEn() {
    return desactivadaEn;
  }

  public String getUltimoMotivo() {
    return ultimoMotivo;
  }

  public UUID getUltimoActorId() {
    return ultimoActorId;
  }

  public ReconciliationStatus getReconciliationStatus() {
    return reconciliationStatus;
  }

  public Instant getLastReconciledAt() {
    return lastReconciledAt;
  }
}
