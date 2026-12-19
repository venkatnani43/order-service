
pipeline {
    agent any

    environment {
        DOCKER_IMAGE = 'venkat434241/order-service'
        OPENSHIFT_PROJECT = 'venkat-43-dev'
        DEPLOYMENT_NAME = 'order-service'
        CONTAINER_NAME = 'order-service'
        OC = 'C:\\OpenShift\\oc.exe'
    }

    stages {

        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Maven Build') {
            steps {
                bat 'mvn clean package'
            }
        }

        stage('Docker Build') {
            steps {
                script {
                    env.IMAGE_TAG = "${BUILD_NUMBER}"
                }

                bat 'docker build -t %DOCKER_IMAGE%:%IMAGE_TAG% .'
            }
        }

        stage('Docker Push') {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'dockerhub-creds',
                        usernameVariable: 'DOCKER_USER',
                        passwordVariable: 'DOCKER_PASSWORD'
                    )
                ]) {
                    bat '''
                    @echo off

                    echo %DOCKER_PASSWORD%| docker login --username %DOCKER_USER% --password-stdin
                    if errorlevel 1 exit /b 1

                    docker push %DOCKER_IMAGE%:%IMAGE_TAG%
                    if errorlevel 1 exit /b 1

                    docker logout
                    '''
                }
            }
        }

        stage('Deploy to OpenShift') {
            steps {
                withCredentials([
                    string(
                        credentialsId: 'openshift-token',
                        variable: 'OPENSHIFT_TOKEN'
                    ),
                    string(
                        credentialsId: 'openshift-server',
                        variable: 'OPENSHIFT_SERVER'
                    )
                ]) {
                    bat '''
                    @echo off

                    "%OC%" login "%OPENSHIFT_SERVER%" --token="%OPENSHIFT_TOKEN%"
                    if errorlevel 1 exit /b 1

                    "%OC%" project %OPENSHIFT_PROJECT%
                    if errorlevel 1 exit /b 1

                    "%OC%" scale deployment/%DEPLOYMENT_NAME% --replicas=1
                    if errorlevel 1 exit /b 1

                    "%OC%" set image deployment/%DEPLOYMENT_NAME% %CONTAINER_NAME%=%DOCKER_IMAGE%:%IMAGE_TAG%
                    if errorlevel 1 exit /b 1

                    "%OC%" rollout status deployment/%DEPLOYMENT_NAME% --timeout=180s
                    if errorlevel 1 exit /b 1

                    "%OC%" get pods
                    '''
                }
            }
        }
    }

    post {
        success {
            echo 'SUCCESS: Application deployed to OpenShift!'
        }

        failure {
            echo 'FAILURE: Check the Jenkins Console Output.'
        }
    }
}
