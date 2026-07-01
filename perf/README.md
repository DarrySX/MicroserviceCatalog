# Pruebas de performance (JMeter)

Plan de carga [`catalogo-load-test.jmx`](catalogo-load-test.jmx) para validar **latencia y throughput** del catálogo bajo carga, antes de producción.

## Qué ejercita
- `GET /api/v1/productos` (lectura, el caso intensivo del catálogo) — asercion de HTTP 200.
- `POST /api/v1/productos` (escritura, requiere rol ADMIN) — asercion de HTTP 201.

Ambos con la cabecera `Authorization: Bearer ${token}`.

## Parámetros (con valores por defecto)
| Propiedad | Defecto | Descripción |
|---|---|---|
| `host` | `localhost` | Host del servicio |
| `port` | `8080` | Puerto |
| `token` | *(vacío)* | JWT válido (rol ADMIN para el POST) |
| `threads` | `50` | Usuarios concurrentes |
| `rampup` | `10` | Segundos de rampa |
| `loops` | `20` | Iteraciones por usuario |

## Ejecución (modo no-GUI, el recomendado para medir)
```bash
# 1. Levantar el servicio (ver README principal) y obtener un JWT válido.
# 2. Ejecutar el plan:
jmeter -n -t perf/catalogo-load-test.jmx \
  -Jhost=localhost -Jport=8080 -Jtoken=<JWT_ADMIN> \
  -Jthreads=100 -Jrampup=20 -Jloops=50 \
  -l perf/resultados.jtl -e -o perf/report

# 3. Abrir el dashboard HTML generado en perf/report/index.html
```

El dashboard reporta throughput, percentiles de latencia (p90/p95/p99) y tasa de error, que son las métricas a validar contra el SLA esperado.
