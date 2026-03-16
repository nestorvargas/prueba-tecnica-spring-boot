# Polizas API – Prueba Técnica Desarrollador Senior

API REST de gestión de pólizas de arrendamiento de inmuebles, desarrollada con Spring Boot 3 y Java 17.

## Tecnologías

- Java 17
- Spring Boot 3.2
- Spring Data JPA + H2 (base de datos en memoria)
- Lombok
- Bean Validation

## Requisitos previos

- JDK 17+
- Maven 3.8+

## ¿Qué es Maven (`mvn`)?

Apache Maven es la herramienta de construcción del proyecto. Se encarga de:

- Descargar las dependencias declaradas en `pom.xml` (Spring Boot, Lombok, H2, etc.) desde Maven Central
- Compilar el código fuente Java
- Ejecutar los tests
- Empaquetar la aplicación en un `.jar` ejecutable
- Lanzar la app con `mvn spring-boot:run`

Es el equivalente en Java de `npm` en Node.js o `pip` en Python. El archivo `pom.xml` cumple el mismo rol que un `package.json`.

## Instalación de dependencias

### Java 17

**macOS (Homebrew):**
```bash
brew install openjdk@17
export JAVA_HOME=/opt/homebrew/opt/openjdk@17
```

**Ubuntu/Debian:**
```bash
sudo apt install openjdk-17-jdk
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64
```

**Windows:** Descargar desde [adoptium.net](https://adoptium.net) e instalar el MSI de Temurin 17.

### Maven

**macOS (Homebrew):**
```bash
brew install maven
```

**Ubuntu/Debian:**
```bash
sudo apt install maven
```

**Windows:** Descargar desde [maven.apache.org](https://maven.apache.org/download.cgi) y agregar `bin/` al PATH.

## Cómo ejecutar

> **Importante:** el proyecto requiere Java 17. Si tu JDK por defecto es una versión superior, especifica `JAVA_HOME` explícitamente.

```bash
cd polizas-api

# Con Java 17 como JDK por defecto
mvn spring-boot:run

# Con Java 17 instalado pero no como default (macOS/Linux)
JAVA_HOME=/opt/homebrew/opt/openjdk@17 mvn spring-boot:run
```

La aplicación levanta en `http://localhost:8080`.

La consola H2 está disponible en `http://localhost:8080/h2-console` con:
- JDBC URL: `jdbc:h2:mem:polizasdb`
- Usuario: `sa`
- Contraseña: *(vacía)*

## Autenticación

Todos los endpoints requieren el header:

```
x-api-key: 123456
```

## Endpoints disponibles

### Pólizas

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/api/v1/polizas` | Listar pólizas (filtros: `tipo`, `estado`) |
| GET | `/api/v1/polizas/{id}/riesgos` | Obtener riesgos de una póliza |
| POST | `/api/v1/polizas/{id}/renovar` | Renovar póliza (+IPC) |
| POST | `/api/v1/polizas/{id}/cancelar` | Cancelar póliza |
| POST | `/api/v1/polizas/{id}/riesgos` | Agregar riesgo (solo COLECTIVA) |

### Riesgos

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| POST | `/api/v1/riesgos/{id}/cancelar` | Cancelar un riesgo |

### CORE Mock

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| POST | `/core-mock/evento` | Mock de integración con CORE transaccional |

## Ejemplos de uso (curl)

**Listar pólizas activas de tipo COLECTIVA:**
```bash
curl -H "x-api-key: 123456" \
  "http://localhost:8080/api/v1/polizas?tipo=COLECTIVA&estado=ACTIVA"
```

**Ver riesgos de la póliza 3:**
```bash
curl -H "x-api-key: 123456" \
  http://localhost:8080/api/v1/polizas/3/riesgos
```

**Renovar póliza (aplica IPC del 3.5%):**
```bash
curl -X POST -H "x-api-key: 123456" \
  http://localhost:8080/api/v1/polizas/1/renovar
```

**Cancelar póliza:**
```bash
curl -X POST -H "x-api-key: 123456" \
  http://localhost:8080/api/v1/polizas/1/cancelar
```

**Agregar riesgo a póliza colectiva:**
```bash
curl -X POST \
  -H "x-api-key: 123456" \
  -H "Content-Type: application/json" \
  -d '{"descripcion": "Apartamento 302 - Edificio Palermo", "valorAsegurado": 180000000}' \
  http://localhost:8080/api/v1/polizas/3/riesgos
```

**Cancelar un riesgo:**
```bash
curl -X POST -H "x-api-key: 123456" \
  http://localhost:8080/api/v1/riesgos/1/cancelar
```

**Enviar evento al CORE mock:**
```bash
curl -X POST \
  -H "x-api-key: 123456" \
  -H "Content-Type: application/json" \
  -d '{"evento": "ACTUALIZACION", "polizaId": 555}' \
  http://localhost:8080/core-mock/evento
```

## Reglas de negocio implementadas

- Una póliza `INDIVIDUAL` solo puede tener 1 riesgo activo
- No se puede renovar una póliza en estado `CANCELADA`
- Cancelar una póliza cancela automáticamente todos sus riesgos
- Solo se pueden agregar riesgos a pólizas de tipo `COLECTIVA`
- La renovación incrementa el canon y la prima según el IPC configurado (default: 3.5%)

## Datos de prueba precargados

| ID | Tipo | Estado | Canon mensual |
|----|------|--------|---------------|
| 1 | INDIVIDUAL | ACTIVA | $1,500,000 |
| 2 | INDIVIDUAL | CANCELADA | $900,000 |
| 3 | COLECTIVA | ACTIVA | $2,000,000 |

## Estructura del proyecto

```
src/
├── main/
│   ├── java/com/seguros/polizas/
│   │   ├── config/          # Filtro API Key y configuración Spring Security
│   │   ├── controller/      # Controladores REST
│   │   ├── dto/             # Objetos de transferencia de datos
│   │   ├── exception/       # Excepciones de negocio y handler global
│   │   ├── model/           # Entidades JPA y enums
│   │   ├── repository/      # Interfaces Spring Data JPA
│   │   └── service/         # Lógica de negocio
│   └── resources/
│       ├── application.properties
│       └── data.sql         # Datos de prueba iniciales
└── test/
    └── java/com/seguros/polizas/
        └── PolizaServiceTest.java
```

## Documentación adicional

- [Módulo 1 – Arquitectura del sistema](docs/modulo1-arquitectura.md)
- [Módulo 3 – Optimización SQL](docs/modulo3-bbdd.md)
- [Módulo 4 – Git y versionamiento](docs/modulo4-git.md)
- [Módulo 5 – Liderazgo técnico](docs/modulo5-liderazgo.md)