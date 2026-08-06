# Gastraap — Plantilla de microservicio backend

Plantilla base para desarrollar microservicios backend de Gastraap con Java 21, Spring Boot, Maven, PostgreSQL 17, Flyway, arquitectura hexagonal, pruebas automatizadas, análisis estático, seguridad de dependencias, SBOM, Docker y CI.

## Requisitos locales

- Java 21.
- Docker Desktop.
- IntelliJ IDEA.
- Git.
- Acceso al repositorio de GitHub.
- Clave NVD para ejecutar localmente el análisis completo de vulnerabilidades.

## Estructura arquitectónica

El código se organiza siguiendo arquitectura hexagonal:

```text
domain
application
infrastructure
```

Reglas principales:

- `domain` contiene el modelo y las reglas de negocio puras.
- `application` contiene casos de uso, puertos de entrada y puertos de salida.
- `infrastructure` contiene adaptadores, configuración técnica y acceso a tecnologías externas.
- El dominio no puede depender de Spring, JPA, controladores ni infraestructura.
- ArchUnit valida automáticamente estas dependencias.

## Compilación y validación local rápida

Durante el desarrollo se utiliza:

```powershell
.\mvnw.cmd clean verify -Ddependency-check.skip=true
```

Esta ejecución valida:

- Compilación.
- Pruebas unitarias.
- Pruebas de integración con PostgreSQL 17 mediante Testcontainers.
- Arquitectura con ArchUnit.
- Formato con Spotless.
- Estilo con Checkstyle.
- Cobertura con JaCoCo.
- Análisis estático con SpotBugs.
- Convergencia y estabilidad de dependencias con Maven Enforcer.
- Generación del SBOM CycloneDX.

El archivo SBOM se genera en:

```text
target/bom.json
```

## Análisis completo de vulnerabilidades

Dependency-Check utiliza la base de vulnerabilidades de NVD.

En IntelliJ, la variable de entorno debe configurarse en:

```text
File
→ Settings
→ Build, Execution, Deployment
→ Build Tools
→ Maven
→ Runner
→ Environment variables
```

Configuración:

```text
Name: NVD_API_KEY
Value: clave real suministrada por NVD
```

La clave real nunca debe guardarse en Git.

Para ejecutar el análisis completo:

```powershell
.\mvnw.cmd clean verify
```

Reportes esperados:

```text
target/dependency-check-report.html
target/dependency-check-report.json
target/dependency-check-report.sarif
```

El build falla cuando se detecta una vulnerabilidad con puntuación CVSS igual o superior al límite configurado.

## Entorno local

La aplicación utiliza el perfil predeterminado:

```text
local
```

Spring Boot administra el archivo:

```text
compose.yaml
```

La zona horaria oficial es:

```text
America/Argentina/Buenos_Aires
```

Los microservicios utilizan internamente el puerto:

```text
8080
```

Dentro de Docker Compose, los servicios se comunican mediante sus nombres y nunca mediante `localhost`.

## Validación con Docker

El entorno de validación aislado se encuentra en:

```text
compose.validation.yml
```

Construcción y arranque:

```powershell
docker compose -f compose.validation.yml up --build -d
```

Consultar estado:

```powershell
docker compose -f compose.validation.yml ps
```

La aplicación y PostgreSQL deben aparecer como:

```text
healthy
```

Healthcheck:

```text
http://localhost:18080/actuator/health
```

Respuesta esperada:

```json
{"status":"UP"}
```

Detener y eliminar el entorno:

```powershell
docker compose -f compose.validation.yml down
```

## Imagen Docker

El `Dockerfile` utiliza una construcción multietapa:

1. Maven y Java 21 compilan y empaquetan la aplicación.
2. Una imagen JRE ejecuta únicamente el archivo JAR.
3. La aplicación se ejecuta con un usuario sin privilegios.
4. El contenedor expone internamente el puerto `8080`.
5. El healthcheck consulta `/actuator/health`.

La construcción omite Dependency-Check para no descargar la base NVD dentro de la imagen.

## Integración continua

El workflow se encuentra en:

```text
.github/workflows/ci.yml
```

Se ejecuta en:

- Pull requests hacia `develop`, `staging` y `master`.
- Push hacia `develop`, `staging` y `master`.
- Ejecución manual mediante `workflow_dispatch`.

El pipeline realiza:

- Validación Maven.
- Pruebas automatizadas.
- Cobertura y análisis estático.
- Verificación de formato y estilo.
- Generación del SBOM.
- Construcción de la imagen Docker.
- Escaneo de vulnerabilidades.
- Publicación de reportes y artefactos.
- Publicación del informe SARIF.
- Restauración y guardado de la caché de Dependency-Check.

## Secreto NVD en GitHub

La organización debe disponer del secreto:

```text
NVD_API_KEY
```

El workflow lo expone únicamente durante el trabajo de seguridad:

```yaml
env:
  NVD_API_KEY: ${{ secrets.NVD_API_KEY }}
```

La clave no debe aparecer en:

- `pom.xml`.
- `.mvn/maven.config`.
- `ci.yml`.
- Archivos `.env`.
- Commits.
- Registros de ejecución.

## Caché de Dependency-Check

La base local de Dependency-Check se almacena en:

```text
~/.m2/repository/org/owasp/dependency-check-data
```

El workflow:

1. Restaura una caché existente.
2. Ejecuta el análisis con la clave NVD.
3. Guarda la base actualizada.
4. Conserva reportes y caché aunque el análisis detecte vulnerabilidades bloqueantes.

La primera ejecución puede tardar más porque debe construir la base inicial. Las siguientes ejecuciones reutilizan la caché y descargan únicamente actualizaciones.

## Flujo Git

Ramas permanentes:

```text
master
staging
develop
```

El desarrollo se realiza en ramas asociadas a una tarea:

```text
tipo/GAS-numero-descripcion
```

Ejemplo:

```text
chore/GAS-002-preparar-entorno-backend
```

Los cambios se integran mediante pull request y revisión.

## Criterio de validación final

La plantilla se considera validada cuando:

- Maven finaliza con `BUILD SUCCESS`.
- Las pruebas unitarias e integrales pasan.
- ArchUnit no detecta violaciones.
- JaCoCo cumple la cobertura mínima.
- Spotless, Checkstyle y SpotBugs pasan.
- Maven Enforcer valida las dependencias.
- Se genera `target/bom.json`.
- Dependency-Check genera sus tres reportes.
- La imagen Docker se construye correctamente.
- PostgreSQL 17 y la aplicación aparecen saludables.
- `/actuator/health` responde `UP`.
- El workflow de GitHub Actions finaliza correctamente.
- Una segunda ejecución del workflow restaura la caché de Dependency-Check.
