def call(Map config = [:]) {
    String composeFile = config.composeFile ?: 'docker-compose.yml'
    String imageTag = config.imageTag ?: 'latest'
    String envFile = config.envFile ?: ''
    boolean pullImages = config.containsKey('pullImages') ? config.pullImages : false

    echo "Deploying with ${composeFile} (IMAGE_TAG=${imageTag})..."
    withEnv([
        "COMPOSE_FILE_PATH=${composeFile}",
        "IMAGE_TAG=${imageTag}",
        "ENV_FILE=${envFile}",
        "PULL_IMAGES=${pullImages}"
    ]) {
        sh '''
            set -e
            if [ -n "$ENV_FILE" ]; then
                if [ "$PULL_IMAGES" = "true" ]; then
                    docker compose -f "$COMPOSE_FILE_PATH" --env-file "$ENV_FILE" pull
                fi
                docker compose -f "$COMPOSE_FILE_PATH" --env-file "$ENV_FILE" up -d --remove-orphans
            else
                if [ "$PULL_IMAGES" = "true" ]; then
                    docker compose -f "$COMPOSE_FILE_PATH" pull
                fi
                docker compose -f "$COMPOSE_FILE_PATH" up -d --remove-orphans
            fi
        '''
    }
    echo 'Deployment successful'
}
