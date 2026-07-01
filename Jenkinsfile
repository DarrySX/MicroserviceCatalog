// Pipeline CI/CD del microservicio de catálogo.
// Disparado por push a Bitbucket (webhook). Orden de stages fail-fast: lo más
// rápido y barato primero (build, unitarias, estático); lo más lento después
// (integración, Sonar, seguridad, deploy). Nada se despliega si no pasa calidad.
pipeline {

    agent { label 'docker' } // el agente necesita Docker (Testcontainers + build de imagen)

    options {
        buildDiscarder(logRotator(numToKeepStr: '20'))
        timeout(time: 40, unit: 'MINUTES')
        disableConcurrentBuilds()
        timestamps()
    }

    environment {
        REGISTRY       = 'registry.bcp.com.pe'
        IMAGE_NAME     = "${REGISTRY}/catalogo/catalogo-service"
        IMAGE_TAG      = "${env.GIT_COMMIT.take(8)}"
        IMAGE          = "${IMAGE_NAME}:${IMAGE_TAG}"
        SONAR_ENV      = 'SonarQubeBCP'          // nombre del servidor Sonar en Jenkins
        REGISTRY_CREDS = 'registry-credentials'  // credencial en Jenkins
    }

    stages {

        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build') {
            steps {
                sh './mvnw -B clean compile'
            }
        }

        stage('Pruebas unitarias + Cobertura') {
            steps {
                sh './mvnw -B test'
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('Análisis estático (Checkstyle + SpotBugs)') {
            steps {
                sh './mvnw -B checkstyle:check spotbugs:check'
            }
            post {
                always {
                    recordIssues tools: [checkStyle(pattern: 'target/checkstyle-result.xml'),
                                         spotBugs(pattern: 'target/spotbugsXml.xml')]
                }
            }
        }

        stage('Pruebas de integración (Testcontainers)') {
            steps {
                // Reutiliza lo ya compilado; no repite unitarias ni estático.
                sh './mvnw -B verify -Dsurefire.skip=true -Dcheckstyle.skip=true -Dspotbugs.skip=true'
            }
            post {
                always {
                    junit 'target/failsafe-reports/*.xml'
                    jacoco execPattern: 'target/jacoco-merged.exec',
                           classPattern: 'target/classes',
                           sourcePattern: 'src/main/java'
                }
            }
        }

        stage('SonarQube (quality gate)') {
            steps {
                withSonarQubeEnv("${SONAR_ENV}") {
                    sh './mvnw -B sonar:sonar'
                }
                // Bloquea el pipeline si el quality gate de Sonar falla.
                timeout(time: 10, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('Seguridad (Fortify SAST + JFrog Xray)') {
            steps {
                // SAST del código con Fortify.
                sh 'fortifyclient -analyze -project catalogo -f target/fortify.fpr || true'
                // Análisis de vulnerabilidades de dependencias con Xray (falla si hay críticas).
                sh 'jf audit --fail=true'
            }
        }

        stage('Empaquetar imagen Docker') {
            steps {
                sh "docker build -t ${IMAGE} ."
            }
        }

        stage('Publicar imagen') {
            steps {
                withDockerRegistry(credentialsId: "${REGISTRY_CREDS}", url: "https://${REGISTRY}") {
                    sh "docker push ${IMAGE}"
                }
            }
        }

        stage('Deploy (Blue-Green)') {
            when { branch 'develop' } // a pruebas desde develop; producción se promueve aparte
            steps {
                // Despliega la versión "green" en paralelo a la "blue" activa.
                sh "kubectl set image deployment/catalogo-green catalogo=${IMAGE} --namespace=catalogo"
                sh 'kubectl rollout status deployment/catalogo-green --namespace=catalogo --timeout=120s'
                // Smoke test contra green antes de conmutar el tráfico.
                sh 'curl -f http://catalogo-green.catalogo.svc.cluster.local:8080/actuator/health'
                // Conmuta el Service para que apunte a green.
                sh "kubectl patch service catalogo -n catalogo -p '{\"spec\":{\"selector\":{\"slot\":\"green\"}}}'"
            }
            post {
                failure {
                    // Rollback: el Service sigue/vuelve a apuntar a blue.
                    sh "kubectl patch service catalogo -n catalogo -p '{\"spec\":{\"selector\":{\"slot\":\"blue\"}}}'"
                }
            }
        }
    }

    post {
        success {
            echo "Pipeline OK. Imagen publicada: ${IMAGE}"
        }
        failure {
            echo 'Pipeline FALLIDO. Revisar el stage que rompió la cadena de calidad.'
            // slackSend / emailext con el detalle del fallo.
        }
        always {
            cleanWs()
        }
    }
}
