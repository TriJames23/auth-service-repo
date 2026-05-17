pipeline {
    agent any

    options {
        timestamps()
        ansiColor('xterm')
    }

    environment {
        SERVICE_NAME = 'auth-service'
        BOOT_MODULE = 'auth-infrastructure'

        DEPLOY_ENV = "${env.DEPLOY_ENV ?: 'dev'}"

        IMAGE_REPOSITORY = "${env.IMAGE_REPOSITORY ?: 'trijames23/auth-service'}"

        CONFIG_REPO_URL = "${env.CONFIG_REPO_URL ?: 'git@github.com:TriJames23/micro-config-repo.git'}"
        CONFIG_REPO_BRANCH = "${env.CONFIG_REPO_BRANCH ?: 'main'}"

        CONFIG_VALUES_PATH = "environments/${DEPLOY_ENV}/${SERVICE_NAME}/values.yaml"

        GITHUB_PACKAGES_CREDENTIALS_ID = "${env.GITHUB_PACKAGES_CREDENTIALS_ID ?: 'github-packages'}"
        DOCKER_REGISTRY_CREDENTIALS_ID = "${env.DOCKER_REGISTRY_CREDENTIALS_ID ?: 'docker-registry'}"
        CONFIG_REPO_SSH_CREDENTIALS_ID = "${env.CONFIG_REPO_SSH_CREDENTIALS_ID ?: 'config-repo-deploy-key'}"
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm

                script {
                    env.GIT_SHA = sh(
                        script: 'git rev-parse --short=12 HEAD',
                        returnStdout: true
                    ).trim()
                }
            }
        }

        stage('Docker Build And Push') {

            steps {

                withCredentials([

                    usernamePassword(
                        credentialsId: env.GITHUB_PACKAGES_CREDENTIALS_ID,
                        usernameVariable: 'GITHUB_ACTOR',
                        passwordVariable: 'GITHUB_TOKEN'),

                    usernamePassword(
                        credentialsId: env.DOCKER_REGISTRY_CREDENTIALS_ID,
                        usernameVariable: 'REGISTRY_USERNAME',
                        passwordVariable: 'REGISTRY_PASSWORD')
                ]) {

                    sh '''
                echo "${REGISTRY_PASSWORD}" | docker login \
                  --username "${REGISTRY_USERNAME}" \
                  --password-stdin

                docker build \
                  --build-arg GITHUB_ACTOR="${GITHUB_ACTOR}" \
                  --build-arg GITHUB_TOKEN="${GITHUB_TOKEN}" \
                  --tag "${IMAGE_REPOSITORY}:${GIT_SHA}" \
                  .
            '''

            // Thêm retry cho docker push
            retry(3) {
                sh '''
                    docker push "${IMAGE_REPOSITORY}:${GIT_SHA}"
                '''
            }
                }
            }
        }

        stage('Update Config Repo') {

            steps {

                withCredentials([
                    sshUserPrivateKey(
                        credentialsId: env.CONFIG_REPO_SSH_CREDENTIALS_ID,
                        keyFileVariable: 'CONFIG_REPO_SSH_KEY')
                ]) {
                    sh '''
                mkdir -p ~/.ssh
                chmod 700 ~/.ssh

                ssh-keyscan github.com >> ~/.ssh/known_hosts
                chmod 644 ~/.ssh/known_hosts

                eval "$(ssh-agent -s)"

                ssh-add "$CONFIG_REPO_SSH_KEY"

                rm -rf config-repo

                git clone \
                  --branch "$CONFIG_REPO_BRANCH" \
                  "$CONFIG_REPO_URL" \
                  config-repo

                python3 - <<PY
from pathlib import Path
import os
import re

config_values_path = os.environ["CONFIG_VALUES_PATH"]
git_sha = os.environ["GIT_SHA"]

path = Path("config-repo") / Path(config_values_path)

content = path.read_text(encoding="utf-8")

updated = re.sub(
    r'(?m)^(\\s*tag:\\s*).*$',
    r'\\1"' + git_sha + '"',
    content
)

path.write_text(updated, encoding="utf-8")
PY

                cd config-repo

                git config user.name "jenkins"
                git config user.email "jenkins@betatrem.local"

                git add "$CONFIG_VALUES_PATH"

                git commit -m "chore($SERVICE_NAME): deploy $GIT_SHA" || true

                git push origin "$CONFIG_REPO_BRANCH"
            '''
                }
            }
        }
    }

    post {
        always {
            sh 'rm -f .ci-settings.xml || true'
        }
    }
}
