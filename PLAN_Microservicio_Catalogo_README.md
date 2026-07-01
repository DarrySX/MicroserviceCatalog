# Microservicio de Catálogo de Productos Financieros
### Plan de implementación paso a paso · Java 17 + Spring Boot 3 · Clean Architecture

> Reto NTT Data / BCP. Este README es el **plan de ejecución**: qué se construye, **en qué orden, con qué herramienta y por qué**. El orden no es arbitrario —sigue la lógica de Clean Architecture (de adentro hacia afuera) y de la pirámide de pruebas.

---

## 1 · Contexto y objetivo

Construir un microservicio que administre el **catálogo de productos financieros** (cuentas, tarjetas, préstamos, seguros): altas, consultas, activación/desactivación, y **ingesta asíncrona** de productos desde sistemas externos vía Kafka, con normalización por fuente.

**¿Por qué un microservicio y no un módulo del monolito?**
- **Despliegue independiente:** el catálogo evoluciona y escala sin arrastrar al resto del core bancario.
- **Aislamiento de fallos:** si el catálogo cae, no tumba transacciones ni cuentas.
- **Escalado selectivo:** las consultas de catálogo son intensivas en lectura; se escala solo este servicio.
- **Bounded context (DDD):** el catálogo es un dominio con lenguaje y reglas propias.

---

## 2 · Stack tecnológico (qué, por qué, y a qué punto de la evaluación responde)

| Herramienta | Rol | Por qué la elijo | Punto |
|---|---|---|---|
| **Java 17 LTS** | Lenguaje | LTS con soporte largo; records, sealed, pattern matching reducen boilerplate | 3 |
| **Spring Boot 3** | Framework | Estándar de la industria bancaria; requiere Java 17; ecosistema maduro | 5 |
| **Maven** | Build & dependencias | Gestión declarativa, estándar corporativo, integra con toda la cadena CI | 8 |
| **PostgreSQL** | BD relacional | Integridad transaccional (ACID) crítica en banca; consultas complejas | 10 |
| **Spring Data JPA** | Persistencia | Abstrae el acceso a datos (patrón Repository); menos SQL manual | 3, 10 |
| **Apache Kafka** | Mensajería | Ingesta asíncrona desacoplada; amortigua picos; resiliencia | 4 |
| **Resilience4j** | Circuit Breaker | Evita fallos en cascada ante dependencias externas | 4 |
| **Spring Security + JWT/OAuth2** | Seguridad | Autenticación stateless en capas; obligatorio en banca | 5 |
| **JUnit 5 + Mockito** | Pruebas unitarias | Aíslan la unidad; base de la calidad | 6 |
| **JaCoCo** | Cobertura | Métrica objetiva (~80% exigido en banca) | 6 |
| **Testcontainers** | Pruebas integración | BD real en Docker; pruebas fiables sin mocks de infraestructura | 6 |
| **JMeter** | Pruebas de performance | Valida comportamiento bajo carga antes de producción | 6 |
| **Checkstyle + SpotBugs** | Análisis estático | Estilo consistente y detección temprana de bugs | 8 |
| **SonarQube** | Calidad de código | Quality gate: deuda técnica, cobertura, code smells | 8 |
| **Fortify / JFrog Xray** | Seguridad de código | SAST y análisis de vulnerabilidades de dependencias | 6, 8 |
| **Actuator + Dynatrace + Kibana** | Observabilidad | Health, métricas, APM y logs con tracing distribuido | 9 |
| **Docker** | Contenedorización | Portabilidad; base para Kubernetes (AKS/EKS) | 7 |
| **Bitbucket + Jenkins** | CI/CD | Automatización del commit al despliegue | 8 |

---

## 3 · Arquitectura: Hexagonal (Ports & Adapters) + Clean Architecture

**¿Por qué?** El dominio (reglas de negocio del catálogo) queda **aislado de la tecnología**. Puedo cambiar PostgreSQL por otra BD, o REST por gRPC, sin tocar la lógica. Y puedo probar el negocio sin levantar Spring ni base de datos. Es lo que se pide literalmente en el reto (SOLID + Clean Architecture).

**La regla de dependencia:** todo apunta hacia el centro. La infraestructura conoce al dominio; el dominio NO conoce la infraestructura.

```
com.bcp.catalogo
├── domain/                      # NÚCLEO — Java puro (cero Spring)
│   ├── model/                   #   entidades y value objects con sus reglas
│   └── exception/               #   excepciones de negocio
├── application/                 # CASOS DE USO + PUERTOS (interfaces)
│   ├── port/in/                 #   puertos de entrada (lo que el sistema hace)
│   ├── port/out/                #   puertos de salida (lo que el sistema necesita)
│   └── service/                 #   implementación de los casos de uso
└── infrastructure/              # ADAPTADORES — aquí vive el framework
    ├── adapter/in/web/          #   REST controllers, DTOs, validación
    ├── adapter/in/messaging/    #   consumidores Kafka
    ├── adapter/out/persistence/ #   JPA (entities, repositories, mappers)
    └── config/                  #   seguridad, Kafka, Resilience4j, beans
```

---

## 4 · Principios transversales (aplican a TODO el código)

- **SOLID:** SRP (una clase, una responsabilidad), OCP (extensión vía Strategy), LSP, ISP (interfaces pequeñas), DIP (depender de puertos, no de implementaciones).
- **Clean Code:** nombres expresivos, funciones cortas (una intención), sin números mágicos, excepciones específicas, sin comentarios que expliquen lo obvio.
- **12-Factor App:** configuración externalizada, logs a stdout, stateless, dependencias declaradas.
- **DTO ≠ Entidad ≠ Dominio:** nunca exponer entidades JPA en el API; mapear siempre. Evita acoplar el contrato público al esquema de BD.
- **Inmutabilidad donde se pueda:** usar `record` para DTOs y value objects.

---

## 5 · Plan de implementación por fases (el ORDEN y su porqué)

> **Por qué este orden:** se construye **de adentro hacia afuera** (Clean Architecture). Primero el dominio puro —lo más estable y valioso—, luego los casos de uso, y al final la infraestructura (lo más volátil). Así el negocio nunca depende de decisiones de framework tomadas después. La seguridad, observabilidad y CI/CD se agregan cuando ya hay algo funcional que proteger y medir.

### FASE 0 · Setup del proyecto
**Qué:** generar el proyecto en Spring Initializr (Maven, Java 17, Spring Boot 3) con dependencias: Web, Data JPA, Validation, PostgreSQL Driver, Kafka, Actuator, Security, Resilience4j.
**Por qué primero:** define el JDK correcto y el `pom.xml` base. API-First: aquí también se define el contrato **OpenAPI** antes de codear.
**Buenas prácticas:** estructura de paquetes hexagonal desde el día uno; `.gitignore`; README; ramas en Bitbucket (`main`, `develop`, `feature/*`).
**Checkpoint:** el proyecto compila y levanta vacío (`mvn spring-boot:run`).

### FASE 1 · Dominio (el corazón)
**Qué:** la entidad `Producto` (id, nombre, tipo, tasa, estado) con sus **reglas de negocio** (validaciones en el constructor, método `desactivar()`), value objects (ej. `TasaInteres`), y excepciones de negocio (`ProductoNoEncontradoException`, `ProductoInvalidoException`).
**Por qué segundo:** es lo más estable y no depende de nada externo. Si el dominio está bien, todo lo demás encaja.
**Buenas prácticas:** Java puro, **sin anotaciones de Spring/JPA**; inmutabilidad; las reglas viven en el dominio, no en el controller. Cubre SRP y encapsulamiento.
**Checkpoint:** tests unitarios del dominio pasan **sin Spring** (rápidos, aislados).

### FASE 2 · Aplicación (casos de uso + puertos)
**Qué:** puertos de entrada (`CrearProductoUseCase`, `ConsultarCatalogoUseCase`), puertos de salida (`ProductoRepositoryPort`), y los `Service` que los implementan orquestando el dominio.
**Por qué tercero:** define **qué hace** el sistema y **qué necesita**, mediante interfaces (DIP), antes de decidir el cómo técnico.
**Buenas prácticas:** el service depende de **puertos (abstracciones)**, nunca de JPA o Kafka. Aquí vive la lógica de aplicación, no de dominio.
**Checkpoint:** tests del service con un `ProductoRepositoryPort` **mockeado** (Mockito) pasan sin BD.

### FASE 3 · Adaptador de persistencia (PostgreSQL)
**Qué:** `ProductoEntity` (JPA), `ProductoJpaRepository` (Spring Data), `ProductoPersistenceAdapter` que **implementa el puerto de salida**, y el `Mapper` entidad↔dominio.
**Por qué ahora:** ya sé qué necesita la aplicación (el puerto); ahora lo satisfago con una tecnología concreta.
**Buenas prácticas:** la entidad JPA vive SOLO en infraestructura; nunca se filtra al dominio ni al API. Migraciones con **Flyway** (versionado del esquema, clave en banca).
**Checkpoint:** prueba de integración con **Testcontainers** (PostgreSQL real en Docker) guarda y recupera un producto.

### FASE 4 · Adaptador web (REST API)
**Qué:** `ProductoController`, DTOs de request/response (`record`), validación con **Bean Validation** (`@Valid`), y manejo global de errores con `@RestControllerAdvice`.
**Por qué ahora:** con el negocio y la persistencia listos, expongo el caso de uso al mundo.
**Buenas prácticas:** el controller depende del **puerto de entrada**, no del service concreto; nunca lógica de negocio en el controller; respuestas de error consistentes (código + mensaje); versionado de API (`/api/v1`).
**Checkpoint:** `POST /api/v1/productos` crea y `GET` lista; errores devuelven 400/404 correctos.

### FASE 5 · Ingesta asíncrona con Kafka + Strategy
**Qué:** un consumidor Kafka (`ProductoKafkaListener`) que recibe productos de fuentes externas, y **normalización con patrón Strategy**: una `NormalizadorStrategy` por cada fuente.
**Por qué ahora:** es una segunda vía de entrada (además del REST); se agrega cuando el core ya funciona. Es tu caso real, el bloque más fuerte de tu entrevista.
**Por qué Kafka y no REST síncrono:** desacopla la recepción del procesamiento; ante un pico de productos, el **topic amortigua** y el servicio procesa a su ritmo sin caerse. Da resiliencia y escalabilidad.
**Por qué Strategy:** agregar una fuente nueva = crear una clase `NormalizadorStrategy`, **sin tocar lo existente** (principio Abierto/Cerrado).
**Buenas prácticas:** manejo de errores con **Dead Letter Queue** (leads/productos que fallan van a un topic de descarte para reproceso); idempotencia (no duplicar si llega el mismo evento dos veces).
**Checkpoint:** publicar un evento en el topic → el producto normalizado aparece en BD.

### FASE 6 · Resiliencia (Circuit Breaker con Resilience4j)
**Qué:** proteger las llamadas a servicios externos (ej. un servicio de tasas o de riesgo) con `@CircuitBreaker` + `@Retry` + método de **fallback**.
**Por qué ahora:** una vez hay integraciones externas, hay que blindarlas.
**Por qué:** si la dependencia falla repetidamente, el circuito se **abre** y responde con un fallback (valor cacheado), evitando fallos en cascada que tumben todo el sistema.
**Buenas prácticas:** timeouts explícitos; fallback que degrada con gracia, no que oculta errores críticos.
**Checkpoint:** simular caída del servicio externo → el circuito abre y responde el fallback.

### FASE 7 · Seguridad (Spring Security + JWT/OAuth2)
**Qué:** configurar `SecurityFilterChain` como **Resource Server** que valida JWT, con autorización por roles (`@PreAuthorize`), sesión **stateless**.
**Por qué ahora:** con los endpoints funcionando, se protegen antes de exponerlos.
**Por qué JWT stateless:** escala perfecto en microservicios (sin sesión compartida); validación de firma sin ir a BD; en banca, validado en el Gateway y revalidado aquí (defensa en capas).
**Buenas prácticas:** roles mínimos necesarios; tokens de vida corta; nunca datos sensibles en el payload; CSRF deshabilitado por ser API stateless.
**Checkpoint:** endpoint protegido rechaza sin token (401) y con rol incorrecto (403).

### FASE 8 · Estrategia de pruebas completa
**Qué:** completar la **pirámide de pruebas** —muchas unitarias (JUnit/Mockito), algunas de integración (Testcontainers), pocas end-to-end—, medir cobertura con **JaCoCo**, y **pruebas de performance con JMeter**.
**Por qué en este punto:** aunque se prueba desde la Fase 1 (TDD ideal), aquí se consolida y se mide el conjunto.
**Buenas prácticas:** patrón **AAA** (Arrange-Act-Assert); nombres de test descriptivos; cobertura ~80% enfocada en lógica de negocio, no en getters; JMeter valida latencia y throughput bajo carga esperada.
**Checkpoint:** `mvn verify` corre todos los tests y JaCoCo reporta ≥80%.

### FASE 9 · Calidad de código (quality gates)
**Qué:** integrar **Checkstyle** (estilo), **SpotBugs** (bugs potenciales), **SonarQube** (deuda técnica, code smells, cobertura) y **Fortify/JFrog Xray** (SAST + vulnerabilidades de dependencias) en el `pom.xml` y el pipeline.
**Por qué ahora:** con código y pruebas listos, se establece la puerta de calidad que todo cambio debe pasar.
**Por qué cada uno:** Checkstyle = consistencia legible; SpotBugs = errores comunes (NPE, recursos sin cerrar); SonarQube = visión global y quality gate que **bloquea** merges si baja la calidad; Fortify/Xray = seguridad, crítico en banca.
**Checkpoint:** el quality gate de SonarQube pasa; sin vulnerabilidades críticas en Xray.

### FASE 10 · Observabilidad
**Qué:** exponer **Actuator** (health, metrics, info), integrar **Dynatrace** (APM) y enviar logs estructurados a **Kibana**, con **tracing distribuido** (correlación de peticiones entre servicios).
**Por qué ahora:** un servicio que va a producción debe poder observarse.
**Por qué:** en microservicios, cuando algo falla necesitas ver la traza completa entre servicios (Dynatrace/Kibana) para diagnosticar rápido. Health checks alimentan a Kubernetes.
**Buenas prácticas:** logs en JSON con `traceId`; nunca loguear datos sensibles (PII, tokens); métricas de negocio además de técnicas.
**Checkpoint:** `/actuator/health` responde UP; una petición se puede rastrear por su traceId.

### FASE 11 · Contenedorización (Docker)
**Qué:** `Dockerfile` multi-stage (build con Maven, runtime con JRE slim) y `docker-compose` para levantar app + PostgreSQL + Kafka localmente.
**Por qué ahora:** empaquetar de forma portable, base para desplegar en Kubernetes (AKS/EKS).
**Buenas prácticas:** imagen mínima (JRE, no JDK); usuario no-root; variables de entorno para config; healthcheck en el contenedor.
**Checkpoint:** `docker-compose up` levanta todo el stack y el servicio responde.

### FASE 12 · CI/CD (Bitbucket + Jenkins)
**Qué:** pipeline en Jenkins disparado por push a Bitbucket, con stages en orden: **build (Maven) → test + JaCoCo → Checkstyle/SpotBugs → SonarQube (quality gate) → Fortify/Xray → empaquetar Docker → deploy**.
**Por qué al final:** el pipeline **automatiza y hace cumplir** todo lo anterior en cada commit.
**Por qué ese orden de stages:** falla rápido y barato —lo más rápido primero (build/tests), lo más lento después (análisis, deploy)—; nada se despliega si no pasa calidad y seguridad.
**Buenas prácticas:** pipeline como código (`Jenkinsfile` versionado); despliegue **Blue-Green o Canary** con rollback; nada manual.
**Checkpoint:** un push a `develop` corre el pipeline completo y despliega al ambiente de pruebas.

---

## 6 · Pirámide de pruebas (cuántas de cada una)

```
        /\        E2E (pocas): flujo completo por HTTP
       /  \
      /----\      Integración (algunas): Testcontainers (BD, Kafka reales)
     /      \
    /--------\    Unitarias (muchas): dominio + casos de uso (JUnit + Mockito)
```
**Por qué esta forma:** las unitarias son rápidas y baratas → muchas. Las E2E son lentas y frágiles → pocas. Invertir la pirámide (muchas E2E) hace la suite lenta e inestable.

---

## 7 · Cómo ejecutar (local)

```bash
# 1. Levantar infraestructura (PostgreSQL + Kafka)
docker-compose up -d

# 2. Compilar y correr pruebas con cobertura
mvn clean verify

# 3. Levantar el servicio
mvn spring-boot:run

# 4. Probar
curl -X POST http://localhost:8080/api/v1/productos \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{"nombre":"Cuenta Sueldo","tipo":"CUENTA","tasaInteres":0.03}'
```

---

## 8 · Definition of Done (checklist de Clean Code y calidad)

- [ ] El dominio no importa ninguna clase de Spring/JPA.
- [ ] Cada clase tiene una sola responsabilidad (SRP).
- [ ] Los services dependen de puertos, no de implementaciones (DIP).
- [ ] Ningún controller contiene lógica de negocio.
- [ ] Nunca se expone una entidad JPA en el API (siempre DTO).
- [ ] Nombres expresivos; funciones cortas; sin números mágicos.
- [ ] Excepciones específicas + manejo global consistente.
- [ ] Cobertura ≥ 80% en lógica de negocio (JaCoCo).
- [ ] Quality gate de SonarQube en verde; sin vulnerabilidades críticas.
- [ ] Endpoints protegidos con JWT y roles.
- [ ] Consumidor Kafka idempotente y con DLQ.
- [ ] Circuit Breaker con fallback en integraciones externas.
- [ ] Logs estructurados con traceId; sin datos sensibles.
- [ ] Pipeline verde de punta a punta.

---

## 9 · Resumen del orden (y la razón de una línea)

| # | Fase | Razón del orden |
|---|---|---|
| 0 | Setup | Sin base no hay nada; define JDK y contrato |
| 1 | Dominio | Lo más estable y valioso, va primero (Clean Arch) |
| 2 | Aplicación | Define qué hace y qué necesita (puertos) |
| 3 | Persistencia | Satisface el puerto con una BD concreta |
| 4 | REST | Expone el caso de uso al mundo |
| 5 | Kafka + Strategy | Segunda vía de entrada; se agrega con el core listo |
| 6 | Circuit Breaker | Blinda las integraciones externas |
| 7 | Seguridad | Protege lo que ya funciona |
| 8 | Pruebas | Consolida y mide la calidad |
| 9 | Quality gates | Puerta que todo cambio debe pasar |
| 10 | Observabilidad | Para poder operar en producción |
| 11 | Docker | Empaqueta de forma portable |
| 12 | CI/CD | Automatiza y hace cumplir todo lo anterior |

---

## Siguiente paso
⏭️ Con este plan aprobado, puedo **generar el proyecto Spring Boot completo y funcional** siguiendo estas fases: código de todas las capas, Kafka + Strategy, Circuit Breaker, seguridad JWT, tests con cobertura, Dockerfile y `Jenkinsfile`. Listo para `mvn spring-boot:run` y para que lo defiendas en la entrevista.
