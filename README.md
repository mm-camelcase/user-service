# user-service

This project is a simple Spring Boot application that can be used for testing CI/CD pipelines and deployments.

## Used by

- [aws-infra-demo](https://github.com/mm-camelcase/aws-infra-demo): lists this image in its service versions. Its current tree has no ECS service for it.
- [k8s-devenv](https://github.com/mm-camelcase/k8s-devenv): installs the Helm chart and uses `skaffold.yaml` to deploy local changes.
- [k8s-remote-devenv](https://github.com/mm-camelcase/k8s-remote-devenv): uses the devfile on the [`che` branch](https://github.com/mm-camelcase/user-service/tree/che).
- [optimised-java](https://github.com/mm-camelcase/optimised-java): links to the Dockerfiles on the branches [`optomised-v1`](https://github.com/mm-camelcase/user-service/tree/optomised-v1), [`v2`](https://github.com/mm-camelcase/user-service/tree/optomised-v2), [`v3`](https://github.com/mm-camelcase/user-service/tree/optomised-v3) and [`v4`](https://github.com/mm-camelcase/user-service/tree/optomised-v4).

## Requirements

- **Java 17 or above**
- **Gradle** (Optional if using the Gradle wrapper provided in the project)

## Project Structure

This project contains a basic CRUD API. It can be run locally using the Gradle wrapper (`./gradlew`) provided in the project.

## Profiles

Set in `src/main/resources/application.yml`.

| Profile | Database | Authentication |
|---|---|---|
| default | H2, in memory | Off. All requests are allowed. |
| `devenv` | PostgreSQL at `db-devenv-postgresql` | `/api/**` needs a token, but the file sets no token issuer. |
| `demo` | PostgreSQL, from `RDS_*` environment variables | Keycloak tokens (JWT), realm `demo-realm`. |

## Branches

| Branch | What it is |
|---|---|
| `main` | The current application. |
| `che` | Adds a devfile and IDE settings for Eclipse Che. |
| `optomised-v0.5` | `openjdk:17-jdk-slim` base image and a shorter workflow. |
| `optomised-v1` | Two stage Dockerfile. |
| `optomised-v2` | Distroless Java 17 runtime image. |
| `optomised-v3` | Gradle and Buildx caching in the workflow. |
| `optomised-v4` | GraalVM native image. |
| `gh-pages` | An early Helm chart repository. No longer used. |

| ![Home page of the service with a button that opens Swagger UI](.artifacts/index2.png) | ![Swagger UI listing the GET, PUT, DELETE and POST endpoints under /api/users](.artifacts/swagger.png) |
|--------------------------------------|------------------------------------------|
| **Index Page**                          | **API Page**                            |


## Common Gradle Commands

Here are some commonly used Gradle commands for managing your Spring Boot project:

- ``./gradlew bootRun`` - Runs the Spring Boot application. App available at http://localhost:8080
- ``./gradlew bootRun  --args='--spring.profiles.active=demo'`` - Run with demo profile
- ``./gradlew bootRun --debug-jvm`` - Run in debug mode
- ``./gradlew build`` - Builds the project and packages it into a JAR.
- ``./gradlew test`` - Runs the unit tests.
- ``./gradlew clean`` - Cleans the project by removing the build directory.
- ``./gradlew bootJar`` - Packages the application as an executable JAR.
- ``./gradlew dependencies`` - Displays the dependency tree for your project.
- ``./gradlew clean build --refresh-dependencies`` - Refresh the Gradle dependencies (useful for build or dependency issues).
- ``make check`` - The one check command. It runs ``./gradlew build``.

## CI/CD Pipeline

A GitHub Actions workflow runs on pushes and pull requests to `main`:

1. **Build**: Gradle builds the JAR and runs the tests.
2. **Docker**: a Docker image is built from the JAR and pushed to Docker Hub and Amazon ECR.
3. **Helm**: the chart in `helm/` is versioned, packaged and pushed to `oci://ghcr.io/mm-camelcase/helm-charts`.

A pull request runs step 1 only. Steps 2 and 3 publish, so they run only on a push to `main`.

## Helm Integration 

The chart package is not public. You need a token to pull it.

To configure Helm to use GitHub Packages for managing Helm charts:

1. **Create a Personal Access Token (PAT)** with the following permissions:

```bash
read:packages
write:packages
delete:packages
repo (if using private repositories)
```

2. **Authenticate to GitHub Container Registry**: Use the following command to log in to the GitHub Container Registry with your PAT:

```bash
helm registry login ghcr.io --username mm-camelcase --password <your-PAT>
```

3. **Access the Helm Chart**: To view or install the Helm chart from GitHub Packages, use the following command:

```bash
helm show chart oci://ghcr.io/mm-camelcase/helm-charts/user-service --devel
```

This allows you to interact with Helm charts stored in GitHub Packages using Helm commands.
