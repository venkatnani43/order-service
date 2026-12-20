pipeline {
    agent any

    environment {
        DOCKER_IMAGE = 'venkat434241/order-service'
        OPENSHIFT_PROJECT = 'venkat-43-dev'
        DEPLOYMENT_NAME = 'order-service'
        CONTAINER_NAME = 'order-service'
        OC = 'D:\\2027\\oc.exe'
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
                    ),
                    string(
                        credentialsId: 'mysql-username',
                        variable: 'DB_USERNAME'
                    ),
                    string(
                        credentialsId: 'mysql-password',
                        variable: 'DB_PASSWORD'
                    )
                ]) {
                    bat '''
                    @echo off

                    echo Logging into OpenShift...

                    "%OC%" login "%OPENSHIFT_SERVER%" --token="%OPENSHIFT_TOKEN%"
                    if errorlevel 1 exit /b 1

                    "%OC%" project %OPENSHIFT_PROJECT%
                    if errorlevel 1 exit /b 1

                    echo Applying ConfigMap...

                    "%OC%" apply -f openshift/configmap.yml
                    if errorlevel 1 exit /b 1

                    echo Creating or updating Secret...

                   "%OC%" create secret generic mysql-secret --from-literal=DB_USERNAME="%DB_USERNAME%" --from-literal=DB_PASSWORD="%DB_PASSWORD%" --dry-run=client -o yaml | "%OC%" apply -f -

                    echo Applying Deployment...

                    "%OC%" apply -f openshift/deployment.yml
                    if errorlevel 1 exit /b 1

                    echo Updating application image...

                    "%OC%" set image deployment/%DEPLOYMENT_NAME% %CONTAINER_NAME%=%DOCKER_IMAGE%:%IMAGE_TAG%
                    if errorlevel 1 exit /b 1

                    echo Waiting for rollout...

                    "%OC%" rollout status deployment/%DEPLOYMENT_NAME% --timeout=180s
                    if errorlevel 1 exit /b 1

                    echo Checking Pods...

                    "%OC%" get pods
                    if errorlevel 1 exit /b 1

                    "%OC%" apply -f openshift/service.yml
                    if errorlevel 1 exit /b 1

                    "%OC%" apply -f openshift/route.yml
                     if errorlevel 1 exit /b 1

                    echo Deployment completed!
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
            echo 'FAILURE: Check Jenkins Console Output.'
        }
    }
}
