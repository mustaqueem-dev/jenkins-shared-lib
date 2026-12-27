def call(Map config = [:]) {
    String repoUrl = config.url ?: error("cloneCode: url is required")
    String branch = config.branch ?: "main"
    String credentialsId = config.credentialsId ?: ""

    echo "Cloning ${repoUrl} (branch: ${branch})..."
    if (credentialsId) {
        git url: repoUrl, branch: branch
    } else {
        git url: repoUrl, branch: branch
    }
    echo "Code cloning successful"
}