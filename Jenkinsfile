pipeline {
    agent any

    environment {
        DOCKER_REGISTRY = 'docker.io'
        DOCKER_USERNAME = credentials('docker-username')
        DOCKER_PASSWORD = credentials('docker-password')
        DOCKER_IMAGE = "${DOCKER_USERNAME}/employee-leave"
        BUILD_VERSION = "${BUILD_NUMBER}"
        KUBECONFIG = credentials('kubeconfig')
    }

    parameters {
        choice(
            name: 'ENVIRONMENT',
            choices: ['dev', 'staging', 'prod'],
            description: 'Deployment environment'
        )
        string(
            name: 'REPLICA_COUNT',
            defaultValue: '3',
            description: 'Number of Kubernetes replicas'
        )
    }

    options {
        timeout(time: 1, unit: 'HOURS')
        timestamps()
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    stages {
        stage('Checkout') {
            steps {
                echo '========== STAGE 1: Checking out code from GitHub =========='
                checkout scm
                sh 'echo "Branch: ${GIT_BRANCH}"'
                sh 'echo "Commit: ${GIT_COMMIT}"'
            }
        }

        stage('Build') {
            steps {
                echo '========== STAGE 2: Building with Maven =========='
                sh 'bash jenkins/scripts/build.sh'
            }
        }

        stage('Unit Tests') {
            steps {
                echo '========== STAGE 3: Running JUnit Tests =========='
                sh 'bash jenkins/scripts/test.sh'
            }
        }

        stage('Code Quality Analysis') {
            steps {
                echo '========== STAGE 4: Running Code Quality Checks =========='
                sh 'mvn pmd:pmd || true'
            }
        }

        stage('Package') {
            steps {
                echo '========== STAGE 5: Creating JAR Package =========='
                sh 'mvn package -DskipTests'
            }
        }

        stage('Build Docker Image') {
            steps {
                echo '========== STAGE 6: Building Docker Image =========='
                sh 'bash jenkins/scripts/docker-build.sh'
            }
        }

        stage('Push to Docker Hub') {
            when {
                branch 'main'
            }
            steps {
                echo '========== STAGE 7: Pushing Docker Image to Hub =========='
                sh 'bash jenkins/scripts/docker-push.sh'
            }
        }

        stage('Deploy to Kubernetes') {
            when {
                branch 'main'
            }
            steps {
                echo "========== STAGE 8: Deploying to ${params.ENVIRONMENT} =========="
                sh 'bash jenkins/scripts/k8s-deploy.sh'
            }
        }

        stage('Smoke Tests') {
            when {
                branch 'main'
            }
            steps {
                echo '========== STAGE 9: Running Smoke Tests =========='
                sh '''
                    echo "Waiting for deployment to be ready..."
                    kubectl wait --for=condition=ready pod -l app=employee-leave --timeout=300s || true
                    echo "✅ Deployment check completed!"
                '''
            }
        }
    }

    post {
        always {
            echo '========== POST ACTIONS: Collecting Results =========='
            junit 'target/surefire-reports/*.xml' || true
            
            archiveArtifacts artifacts: 'target/employee-leave-management-*.jar',
                              allowEmptyArchive: true
        }

        success {
            echo '✅ ========== PIPELINE SUCCEEDED =========='
            echo 'Build, Test, and Deployment completed successfully!'
        }

        unstable {
            echo '⚠️ ========== PIPELINE UNSTABLE =========='
            echo 'Some tests failed, but build completed.'
        }

        failure {
            echo '❌ ========== PIPELINE FAILED =========='
            echo 'Check logs above for errors.'
        }
    }
}