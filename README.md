# Microservicio de Catálogo de Productos Financieros

Microservicio que administra el catálogo de productos financieros (cuentas, tarjetas, préstamos, seguros): altas, consultas, activación/desactivación e **ingesta asíncrona** desde sistemas externos vía Kafka, con normalización por fuente.

Construido con **arquitectura hexagonal (Ports & Adapters) + Clean Architecture**, siguiendo SOLID y Clean Code. El dominio es Java puro, aislado de todo framework.

> El plan de construcción paso a paso está en [PLAN_Microservicio_Catalogo_README.md](PLAN_Microservicio_Catalogo_README.md).

---

## Stack tecnológico

- **Java 17 LTS** + **Spring Boot 3.5**
- **Maven** (con wrapper `mvnw`, no requiere Maven instalado)
- **PostgreSQL** + **Spring Data JPA** + **Flyway** (migraciones versionadas)
- **Apache Kafka** (ingesta asíncrona; patrón Strategy por fuente; DLQ; idempotencia)
- **Resilience4j** (Circuit Breaker + Retry + fallback)
- **Spring Security** (Resource Server JWT, stateless)
- **springdoc-openapi** (Swagger UI)
- **JUnit 5 + Mockito + Testcontainers + JaCoCo** (pruebas y cobertura)
- **Checkstyle + SpotBugs + SonarQube** (calidad)
- **Actuator + Micrometer (Prometheus, Tracing/Brave) + logs JSON ECS** (observabilidad)
- **Docker + docker-compose** · **Jenkins** (CI/CD)

---

## Arquitectura

La regla de dependencia apunta siempre hacia el centro: la infraestructura conoce al dominio, nunca al revés.

```
com.bcp.catalogo
├── domain/                      # NÚCLEO — Java puro (cero Spring)
│   ├── model/                   #   Producto, TasaInteres, TipoProducto, EstadoProducto
│   └── exception/               #   excepciones de negocio
├── application/                 # CASOS DE USO + PUERTOS (interfaces)
│   ├── port/in/                 #   puertos de entrada (lo que el sistema hace)
│   ├── port/out/                #   puertos de salida (lo que el sistema necesita)
│   └── service/                 #   implementación de los casos de uso (sin Spring)
└── infrastructure/              # ADAPTADORES — aquí vive el framework
    ├── adapter/in/web/          #   REST controllers, DTOs, manejo de errores
    ├── adapter/in/messaging/    #   consumidor Kafka + normalización (Strategy)
    ├── adapter/out/persistence/ #   JPA (entidades, repositorios, mappers)
    ├── adapter/out/tasas/       #   cliente REST externo con Circuit Breaker
    ├── observability/           #   métricas de negocio
    └── config/                  #   seguridad, Kafka, Resilience4j, OpenAPI, wiring
```

---

## Cómo ejecutar

### Opción A — Stack completo con Docker (recomendado)

Levanta app + PostgreSQL + Kafka:

```bash
docker compose up --build
```

El servicio queda en `http://localhost:8080`. Para detener y limpiar:

```bash
docker compose down -v
```

### Opción B — Local con Maven

Requiere PostgreSQL y Kafka accesibles (puedes levantar solo la infra con `docker compose up postgres kafka`).

```bash
./mvnw spring-boot:run
```

La configuración se externaliza por variables de entorno (12-Factor); ver [application.yml](src/main/resources/application.yml). Perfil de producción (logs JSON) con `SPRING_PROFILES_ACTIVE=prod`.

---

## Documentación de la API (Swagger)

Con el servicio arriba:

- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **OpenAPI JSON:** http://localhost:8080/v3/api-docs

Swagger incluye el botón **Authorize** para pegar el JWT (Bearer) y probar los endpoints protegidos.

---

## Autenticación (JWT)

El servicio es un **Resource Server** stateless que valida JWT firmados con HS256. El rol se toma del claim `roles`. Escritura (`POST`/`PATCH`) exige rol **ADMIN**; la lectura, cualquier usuario autenticado.

Para la demo local, genera un token con el secreto de desarrollo:

```bash
SECRET='clave-de-desarrollo-local-cambiar-en-produccion-min-32-bytes'
header=$(printf '{"alg":"HS256","typ":"JWT"}' | openssl base64 -e -A | tr '+/' '-_' | tr -d '=')
payload=$(printf '{"sub":"demo","roles":["ADMIN"],"exp":%s}' $(($(date +%s)+3600)) | openssl base64 -e -A | tr '+/' '-_' | tr -d '=')
sig=$(printf '%s' "$header.$payload" | openssl dgst -sha256 -hmac "$SECRET" -binary | openssl base64 -e -A | tr '+/' '-_' | tr -d '=')
TOKEN="$header.$payload.$sig"
echo "$TOKEN"
```

> Alternativa: usar [jwt.io](https://jwt.io) con `alg: HS256`, el mismo secreto, y payload `{"sub":"demo","roles":["ADMIN"]}`.

---

## Endpoints

| Método | Ruta | Descripción | Rol |
|---|---|---|---|
| `POST` | `/api/v1/productos` | Crear producto | ADMIN |
| `GET` | `/api/v1/productos` | Listar productos | autenticado |
| `GET` | `/api/v1/productos/{id}` | Consultar por id | autenticado |
| `PATCH` | `/api/v1/productos/{id}/activar` | Activar producto | ADMIN |
| `PATCH` | `/api/v1/productos/{id}/desactivar` | Desactivar producto | ADMIN |
| `GET` | `/api/v1/tasas/{tipo}` | Tasa de referencia (con fallback) | autenticado |
| `GET` | `/actuator/health` | Health (liveness/readiness) | público |

### Ejemplos

```bash
# Crear un producto (requiere token ADMIN)
curl -X POST http://localhost:8080/api/v1/productos \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Cuenta Sueldo","tipo":"CUENTA","tasaInteres":0.03}'

# Listar
curl http://localhost:8080/api/v1/productos -H "Authorization: Bearer $TOKEN"
```

---

## Ingesta asíncrona (Kafka)

El servicio consume productos de fuentes externas desde el topic `catalogo.productos.entrada` y los normaliza según su `fuente` (patrón Strategy). Fuentes de ejemplo:

- `CORE_BANCARIO` — tipo por código (`"01"`→CUENTA…), tasa ya en fracción.
- `PARTNER_FINTECH` — tipo por nombre, tasa en porcentaje (se divide entre 100).

Ejemplo de evento:

```json
{ "idExterno": "EXT-1", "fuente": "CORE_BANCARIO", "nombre": "Cuenta Digital", "tipo": "01", "tasa": 0.035 }
```

La ingesta es **idempotente** (no duplica ante reenvíos) y los mensajes que fallan tras los reintentos van a la **DLQ** `catalogo.productos.dlq`.

---

## Pruebas y cobertura

```bash
./mvnw verify
```

Ejecuta la pirámide completa: unitarias (surefire), integración con Testcontainers (failsafe), y los quality gates. Requiere **Docker** para las pruebas de integración.

- Cobertura **JaCoCo** ≥ 80% (gate que rompe el build): reporte en `target/site/jacoco/index.html`.
- **Performance** con JMeter: ver [perf/](perf/).

---

## Calidad de código

| Herramienta | Fase Maven | Qué valida |
|---|---|---|
| Checkstyle | `validate` | estilo consistente |
| SpotBugs | `verify` | bugs potenciales |
| JaCoCo | `verify` | cobertura ≥ 80% |
| SonarQube | `mvn sonar:sonar` (CI) | quality gate |

Configuración en [config/checkstyle](config/checkstyle) y [config/spotbugs](config/spotbugs).

---

## Observabilidad

- `GET /actuator/health` — estado (incluye BD, circuit breakers; probes para Kubernetes).
- `GET /actuator/prometheus` — métricas (técnicas + de negocio `catalogo.productos.creados`).
- **Tracing** distribuido (Micrometer/Brave): cada petición lleva `traceId`/`spanId`.
- **Logs JSON (ECS)** en el perfil `prod`, listos para Kibana.

---

## CI/CD

Pipeline como código en [Jenkinsfile](Jenkinsfile), disparado por push a Bitbucket. Detalle del flujo, stages y despliegue Blue-Green en [docs/CICD.md](docs/CICD.md).

---

## Estructura del repositorio

```
.
├── src/                     # código y pruebas
├── config/                  # configuración de Checkstyle y SpotBugs
├── perf/                    # plan de carga JMeter
├── docs/                    # documentación (CI/CD)
├── Dockerfile               # imagen multi-stage (JRE slim, no-root)
├── docker-compose.yml       # stack local (app + PostgreSQL + Kafka)
├── Jenkinsfile              # pipeline CI/CD
└── pom.xml
```
