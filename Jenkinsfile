
pipeline {
    agent any

    environment {
        DOCKER_IMAGE = 'venkat434241/order-service'
        OPENSHIFT_PROJECT = 'venkat-43-dev'
        DEPLOYMENT_NAME = 'order-service'
        CONTAINER_NAME = 'order-service'
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build') {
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
                    echo %DOCKER_PASSWORD%| docker login -u %DOCKER_USER% --password-stdin
                    if errorlevel 1 exit /b 1

                    docker push %DOCKER_IMAGE%:%IMAGE_TAG%
                    if errorlevel 1 exit /b 1

                    docker logout
                    '''
                }
            }
        }

        stage('OpenShift Deployment') {
            steps {
                withCredentials([
                    string(credentialsId: 'openshift-token', variable: 'OPENSHIFT_TOKEN'),
                    string(credentialsId: 'openshift-server', variable: 'OPENSHIFT_SERVER')
                ]) {
                    bat '''
                    @echo off
                    oc login "%OPENSHIFT_SERVER%" --token="%OPENSHIFT_TOKEN%"
                    if errorlevel 1 exit /b 1

                    oc project %OPENSHIFT_PROJECT%
                    if errorlevel 1 exit /b 1

                    oc scale deployment/%DEPLOYMENT_NAME% --replicas=1
                    if errorlevel 1 exit /b 1

                    oc set image deployment/%DEPLOYMENT_NAME% %CONTAINER_NAME%=%DOCKER_IMAGE%:%IMAGE_TAG%
                    if errorlevel 1 exit /b 1

                    oc rollout status deployment/%DEPLOYMENT_NAME% --timeout=180s
                    if errorlevel 1 exit /b 1

                    oc get pods
                    '''
                }
            }
        }
    }

    post {
        success {
            echo 'Application successfully deployed to OpenShift!'
        }
        failure {
            echo 'Build or deployment failed. Check Jenkins console output.'
        }
    }
}
