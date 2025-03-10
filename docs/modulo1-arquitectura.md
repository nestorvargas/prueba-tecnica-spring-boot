# Módulo 1 – Diseño de Sistema: Plataforma de Gestión de Pólizas

## 1. Arquitectura de Alto Nivel

La plataforma se diseña como un sistema de **microservicios** orientado a eventos, expuesto a través de un API Gateway, con integración hacia el CORE transaccional legado mediante un patrón Adapter.

```
                        ┌─────────────────────────────────────────────────────┐
                        │                   API GATEWAY                        │
                        │  (Autenticación, Rate Limiting, Routing, Logging)   │
                        └───────────┬─────────────┬──────────────┬────────────┘
                                    │             │              │
                      ┌─────────────▼──┐  ┌───────▼──────┐  ┌──▼──────────────┐
                      │ Servicio de    │  │ Servicio de  │  │ Servicio de     │
                      │   Pólizas      │  │  Riesgos     │  │ Notificaciones  │
                      │  (Spring Boot) │  │ (Spring Boot)│  │  (Spring Boot)  │
                      └────────┬───────┘  └──────┬───────┘  └────────┬────────┘
                               │                 │                    │
                      ┌────────▼─────────────────▼────────────────────▼────────┐
                      │                   Message Broker (Kafka)                │
                      │          (poliza.creada / poliza.renovada /             │
                      │           poliza.cancelada / riesgo.cancelado)          │
                      └────────────────────────────┬───────────────────────────┘
                                                   │
                      ┌────────────────────────────▼───────────────────────────┐
                      │              CORE Adapter (Weblogic / REST)             │
                      │        Adapter agnóstico de integración con CORE        │
                      └────────────────────────────────────────────────────────┘

     ┌──────────────────┐    ┌──────────────────┐    ┌──────────────────────┐
     │  BD Pólizas      │    │  BD Riesgos      │    │  BD Notificaciones   │
     │  (PostgreSQL)    │    │  (PostgreSQL)    │    │  (PostgreSQL)        │
     └──────────────────┘    └──────────────────┘    └──────────────────────┘
```

## 2. Patrones de Arquitectura Seleccionados

### Patrón 1: Arquitectura Hexagonal (Ports & Adapters)
**Justificación:** Permite aislar la lógica de negocio (dominio) de los detalles de infraestructura (BD, CORE legado, HTTP). El servicio de Pólizas define puertos de entrada (API REST) y puertos de salida (repositorio, CORE adapter, notificaciones), haciendo que la lógica de renovación con IPC sea completamente independiente del medio de persistencia. Esto facilita los tests unitarios y la evolución del sistema sin afectar las reglas de negocio.

### Patrón 2: Event-Driven Architecture
**Justificación:** Las operaciones de negocio (crear póliza, renovar, cancelar) generan eventos publicados en Kafka. El Servicio de Notificaciones consume estos eventos de forma asíncrona para enviar correos/SMS, y el CORE Adapter los consume para mantener el sistema legado sincronizado. Esto desacopla los servicios, mejora la resiliencia (si el servicio de notificaciones falla, las pólizas siguen operando) y permite auditoría completa del ciclo de vida de cada póliza.

### Patrón 3: CQRS (Command Query Responsibility Segregation)
**Justificación:** Las consultas de pólizas (listado por tipo/estado, reportes) tienen patrones de acceso muy diferentes a las escrituras (renovación, cancelación). Con CQRS se puede optimizar la lectura con una proyección desnormalizada (ej: Elasticsearch para búsquedas complejas) sin afectar la escritura transaccional. Además, dado el volumen de pólizas en una aseguradora, las consultas escaladas independientemente evitan la degradación de las transacciones críticas.

## 3. Modelo de Datos Principal

### Entidad: Poliza
| Campo | Tipo | Descripción |
|-------|------|-------------|
| id | UUID | Identificador único |
| tipo | Enum (INDIVIDUAL, COLECTIVA) | Tipo de póliza |
| estado | Enum (ACTIVA, RENOVADA, CANCELADA) | Estado actual |
| periodoVigenciaMeses | Integer | Duración del período |
| canonMensual | Decimal | Valor canon mensual |
| prima | Decimal | canonMensual × periodoVigenciaMeses |
| fechaInicio | Date | Inicio de vigencia |
| fechaFin | Date | Fin de vigencia |
| tomador | FK → Persona | Para pólizas individuales: arrendatario |
| asegurado | FK → Persona | Para pólizas individuales: arrendatario |
| beneficiario | FK → Persona | Arrendador |

### Entidad: Riesgo
| Campo | Tipo | Descripción |
|-------|------|-------------|
| id | UUID | Identificador único |
| polizaId | FK → Poliza | Póliza a la que pertenece |
| descripcion | String | Descripción del riesgo / inmueble |
| valorAsegurado | Decimal | Valor del bien asegurado |
| estado | Enum (ACTIVO, CANCELADO) | Estado del riesgo |

### Entidad: Persona
| Campo | Tipo | Descripción |
|-------|------|-------------|
| id | UUID | Identificador único |
| tipoDocumento | String | CC, NIT, CE, etc. |
| numeroDocumento | String | Número de documento |
| nombre | String | Nombre completo o razón social |
| email | String | Correo electrónico |
| telefono | String | Teléfono / celular |

### Restricciones de negocio en modelo:
- Una póliza `INDIVIDUAL` solo puede tener **1 riesgo** activo
- Una póliza `COLECTIVA` puede tener **1..N riesgos**
- Al cancelar una póliza, todos sus riesgos cambian a `CANCELADO`
- La renovación crea una nueva vigencia ajustando canonMensual con el IPC vigente

## 4. Estrategias de Calidad

### Escalabilidad
- Cada microservicio se despliega en contenedores Docker orquestados con Kubernetes
- Horizontal Pod Autoscaler (HPA) basado en CPU/memoria
- El servicio de Pólizas y Riesgos pueden escalar independientemente
- Cache de consultas frecuentes con Redis (listados paginados por estado/tipo)

### Logs y Observabilidad
- **Logging estructurado** (JSON) con correlationId por request (MDC)
- Stack ELK (Elasticsearch + Logstash + Kibana) para centralización y búsqueda
- **Métricas** con Micrometer + Prometheus + Grafana (latencia, tasa de errores, throughput)
- **Trazabilidad distribuida** con OpenTelemetry + Jaeger para rastrear flujos cross-servicio
- Health checks con Spring Actuator expuestos a Kubernetes

### Tolerancia a Fallos
- **Circuit Breaker** (Resilience4j) en las llamadas al CORE Adapter: si el CORE falla, los cambios se encolan en Kafka y se procesan al recuperarse
- **Retry con backoff exponencial** para reintentos hacia servicios externos
- **Bulkhead** para aislar el pool de threads del CORE de los demás servicios
- Base de datos con réplicas de lectura y failover automático (AWS RDS Multi-AZ)

### Versionamiento de APIs
- Versionamiento en el path: `/api/v1/polizas`, `/api/v2/polizas`
- Versión anterior se mantiene en modo deprecado durante 6 meses con header de advertencia
- Contratos de API gestionados con OpenAPI 3.0 (Swagger)
- Consumer-Driven Contract Testing con Pact para evitar breaking changes

## 5. Diagrama de Componentes

```
Cliente (Front / App Móvil)
        │
        ▼
┌───────────────────────┐
│     API Gateway       │  ← Autenticación OAuth2/JWT, Rate Limiting,
│  (Kong / AWS API GW)  │    Logging centralizado, SSL Termination
└──────────┬────────────┘
           │
    ┌──────┴──────────────────────────────────────┐
    │                                              │
    ▼                                              ▼
┌───────────────────┐                  ┌───────────────────┐
│ Servicio Pólizas  │                  │ Servicio Riesgos  │
│ (Spring Boot)     │ ◄──────────────► │ (Spring Boot)     │
│ Puerto: 8081      │    REST/gRPC      │ Puerto: 8082      │
└────────┬──────────┘                  └────────┬──────────┘
         │                                      │
         │  Publica eventos                     │ Publica eventos
         ▼                                      ▼
┌────────────────────────────────────────────────────────┐
│              Apache Kafka (Message Broker)             │
│  Topics: poliza.events / riesgo.events                 │
└────────────┬───────────────────────┬───────────────────┘
             │                       │
             ▼                       ▼
┌─────────────────────┐   ┌──────────────────────────┐
│ Servicio            │   │   CORE Adapter           │
│ Notificaciones      │   │   (Spring Integration /  │
│ (Email/SMS)         │   │    WebLogic MDB)          │
│ Puerto: 8083        │   │   Puerto: 8084            │
└─────────────────────┘   └──────────┬───────────────┘
                                     │
                                     ▼
                          ┌──────────────────────┐
                          │  Sistema CORE Legado │
                          │  (WebLogic / SOAP)   │
                          └──────────────────────┘

Persistencia:
 ├── PostgreSQL (Pólizas) — Primary + Read Replica
 ├── PostgreSQL (Riesgos) — Primary + Read Replica
 └── Redis (Cache consultas frecuentes)
```