def call(Map config = [:]) {
    String imageName = config.imageName ?: error('dockerPush: imageName is required')
    String imageTag = config.imageTag ?: 'latest'
    String credentialsId = config.credentialsId ?: error('dockerPush: credentialsId is required')
    String namespace = config.namespace ?: ''
    boolean pushLatest = config.containsKey('pushLatest') ? config.pushLatest : true

    withCredentials([
        usernamePassword(
            credentialsId: credentialsId,
            usernameVariable: 'DOCKER_USER',
            passwordVariable: 'DOCKER_PASS'
        )
    ]) {
        withEnv([
            "IMAGE_NAME=${imageName}",
            "IMAGE_TAG=${imageTag}",
            "DOCKER_NAMESPACE=${namespace}",
            "PUSH_LATEST=${pushLatest}"
        ]) {
            try {
                sh '''
                    set -e
                    TARGET_REPO="${DOCKER_NAMESPACE:-$DOCKER_USER}/${IMAGE_NAME}"

                    echo "$DOCKER_PASS" | docker login -u "$DOCKER_USER" --password-stdin
                    docker tag "${IMAGE_NAME}:${IMAGE_TAG}" "${TARGET_REPO}:${IMAGE_TAG}"
                    docker push "${TARGET_REPO}:${IMAGE_TAG}"

                    if [ "$PUSH_LATEST" = "true" ]; then
                        docker tag "${IMAGE_NAME}:${IMAGE_TAG}" "${TARGET_REPO}:latest"
                        docker push "${TARGET_REPO}:latest"
                    fi
                '''
            } finally {
                sh 'docker logout || true'
            }
        }
    }
    echo "Docker image pushed successfully (tag: ${imageTag})"
}
