pipeline {
    agent any

    triggers {
        pollSCM('* * * * *')
    }

    options {
        buildDiscarder(logRotator(numToKeepStr: '10'))
        disableConcurrentBuilds()
    }

    environment {
        APP_PORT       = '8142'
        IMAGE_NAME     = 'shopcalc-142'
        CONTAINER_NAME = 'shopcalc-142'
        REG_NO         = 'SP23-BSE-142'
    }

    stages {
        stage('Build') {
            steps {
                sh 'mvn -B clean compile'
            }
        }

        stage('Test') {
            steps {
                sh 'mvn -B test'
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('Package') {
            steps {
                sh 'mvn -B package -DskipTests'
                archiveArtifacts artifacts: 'target/shopcalc.jar', fingerprint: true
            }
        }

        stage('Docker Image Build') {
            steps {
                sh '''
                    set -euo pipefail
                    docker build -t "${IMAGE_NAME}:${BUILD_NUMBER}" -t "${IMAGE_NAME}:latest" .
                    docker images "${IMAGE_NAME}"
                '''
            }
        }

        stage('Manual Approval') {
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    input message: "Approve deployment of ${IMAGE_NAME}:${BUILD_NUMBER} to port ${APP_PORT}?",
                          ok: 'Deploy'
                }
            }
        }

        stage('Deploy') {
            steps {
                sh '''
                    set -euo pipefail
                    docker rm -f "${CONTAINER_NAME}" || true
                    docker run -d \
                      --name "${CONTAINER_NAME}" \
                      --restart unless-stopped \
                      -e "REG_NO=${REG_NO}" \
                      -p "${APP_PORT}:8080" \
                      "${IMAGE_NAME}:${BUILD_NUMBER}"
                    docker ps --filter "name=${CONTAINER_NAME}"
                '''
            }
        }

        stage('Smoke Test') {
            steps {
                sh '''
                    set -euo pipefail
                    echo "Waiting for ${CONTAINER_NAME} on port ${APP_PORT}..."
                    for i in $(seq 1 15); do
                      if curl -fsS "http://localhost:${APP_PORT}/health" | grep -qx "OK"; then
                        echo "Health check passed on attempt ${i}"
                        break
                      fi
                      if [ "$i" -eq 15 ]; then
                        echo "ERROR: ${CONTAINER_NAME} failed health check on port ${APP_PORT}"
                        docker logs "${CONTAINER_NAME}" || true
                        exit 1
                      fi
                      sleep 1
                    done

                    RES1=$(curl -fsS "http://localhost:${APP_PORT}/score?x=5" | tr -d '\r\n')
                    echo "/score?x=5 -> ${RES1} (expected 57)"
                    if [ "${RES1}" != "57" ]; then
                      echo "SMOKE TEST FAILED: expected 57 for x=5, got '${RES1}'"
                      exit 1
                    fi

                    RES2=$(curl -fsS "http://localhost:${APP_PORT}/score?x=10" | tr -d '\r\n')
                    echo "/score?x=10 -> ${RES2} (expected 102)"
                    if [ "${RES2}" != "102" ]; then
                      echo "SMOKE TEST FAILED: expected 102 for x=10, got '${RES2}'"
                      exit 1
                    fi

                    BANNER=$(curl -fsS "http://localhost:${APP_PORT}/" | tr -d '\r\n')
                    echo "/ -> ${BANNER}"
                    echo "Smoke tests PASSED for two /score inputs (x=5 -> 57, x=10 -> 102)."
                '''
            }
        }
    }

    post {
        success {
            echo "SUCCESS: Build #${BUILD_NUMBER} deployed ${IMAGE_NAME}:${BUILD_NUMBER} (RegNo: ${REG_NO}) on port ${APP_PORT} and passed all smoke tests."
        }
        failure {
            echo "FAILURE: Build #${BUILD_NUMBER} failed. Deployment was blocked or smoke test failed; check stage logs and JUnit results."
        }
        always {
            echo "Cleaning up unused Docker images..."
            sh 'docker image prune -f || true'
        }
    }
}
