# CI/CD — Bitbucket + Jenkins

Pipeline como código en [`Jenkinsfile`](../Jenkinsfile), versionado junto al código. **Bitbucket** aloja el repositorio y dispara **Jenkins** en cada push.

## Flujo

```
push a Bitbucket ──(webhook)──> Jenkins ejecuta el Jenkinsfile
                                   │
   Build ─ Unitarias+JaCoCo ─ Checkstyle/SpotBugs ─ Integración ─ Sonar(QG) ─ Fortify/Xray ─ Docker ─ Deploy
   (rápido y barato primero ───────────────────────────────────> lento después; nada se despliega sin pasar calidad)
```

**Por qué este orden:** falla rápido y barato. Un error de compilación o una prueba unitaria rota corta el pipeline en segundos, sin gastar en pruebas de integración, análisis pesado ni despliegue.

## Stages (resumen)

| # | Stage | Qué hace | Falla si… |
|---|---|---|---|
| 1 | Build | `mvn clean compile` | no compila |
| 2 | Unitarias + Cobertura | `mvn test` + JaCoCo | falla un test |
| 3 | Análisis estático | `mvn checkstyle:check spotbugs:check` | hay violaciones |
| 4 | Integración | `mvn verify` (failsafe, Testcontainers) + gate cobertura ≥80% | falla una IT o baja la cobertura |
| 5 | SonarQube | `mvn sonar:sonar` + `waitForQualityGate` | el quality gate no pasa |
| 6 | Seguridad | Fortify (SAST) + JFrog Xray (dependencias) | hay vulnerabilidades críticas |
| 7 | Empaquetar | `docker build` | — |
| 8 | Publicar | `docker push` al registry | — |
| 9 | Deploy | Blue-Green en Kubernetes con rollback | el smoke test de green falla → rollback a blue |

## Configuración requerida en Jenkins

**Plugins:** Pipeline, Bitbucket Branch Source (o Bitbucket webhook), SonarQube Scanner, Warnings NG (`recordIssues`), JaCoCo, Docker Pipeline, Kubernetes CLI.

**Credenciales** (IDs referenciados en el Jenkinsfile):
- `registry-credentials` — usuario/token del registry de imágenes.
- Token de SonarQube asociado al servidor `SonarQubeBCP` (Manage Jenkins → System → SonarQube servers).
- Kubeconfig del clúster de destino.

**Agente:** etiqueta `docker`, con Docker disponible (Testcontainers y build de imagen) y `kubectl` en el PATH.

## Webhook en Bitbucket

En el repositorio: **Settings → Webhooks → Add webhook**
- URL: `https://<jenkins>/bitbucket-hook/`
- Eventos: *Repository push* (y *Pull request* si se validan PRs).

## Estrategia de ramas y despliegue

- `feature/*` → build + pruebas + calidad (sin deploy).
- `develop` → todo lo anterior + **deploy Blue-Green al ambiente de pruebas** (stage con `when { branch 'develop' }`).
- `main` → release; la promoción a producción se hace de forma controlada (Canary o Blue-Green con aprobación manual).

**Blue-Green:** se despliega la versión nueva (*green*) en paralelo a la activa (*blue*), se valida con un smoke test a `/actuator/health`, y solo entonces se conmuta el `Service`. Si algo falla, el `post { failure }` revierte el selector a *blue* — **rollback inmediato, sin downtime**.
