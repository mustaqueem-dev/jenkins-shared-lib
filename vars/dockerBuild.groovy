def call(Map config = [:]) {
    String imageName = config.imageName ?: error('dockerBuild: imageName is required' )
    String imageTag = config.imageTag ?: 'latest'
    String dockerfile = config.dockerfile ?: 'Dockerfile'
    String context = config.context ?: '.'

    echo "Building Docker image ${imageName}:${imageTag}..."
    withEnv([
        "IMAGE_NAME=${imageName}",
        "IMAGE_TAG=${imageTag}",
        "DOCKERFILE=${dockerfile}",
        "BUILD_CONTEXT=${context}"
    ]) {
        sh '''
            set -e 
            docker build -f "$DOCKERFILE" -t "${IMAGE_NAME}:${IMAGE_TAG}" "${BUILD_CONTEXT}"
        '''
    }
    echo 'Docker build successful'

}