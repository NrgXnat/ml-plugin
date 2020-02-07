pipeline {
    agent any
    stages {
        stage ('Initialize') {
            steps {
                sh '''
                    echo "PATH = ${PATH}"
                '''
            }
        }
        stage ('Build') {
            steps {
                sh './gradlew clean jar publish'
            }
            post {
              	always {
					fileOperations([fileDeleteOperation(includes: '*.log')])
                }
                success {
                    archiveArtifacts artifacts: 'build/libs/*.jar', excludes: '*-beans-*.jar', fingerprint: true
                }
            }
        }
    }
}

