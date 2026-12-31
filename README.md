<h1 align="center">user-service</h1>

<p align="center">
  <strong>A small users API for testing pipelines.</strong><br>
  A Spring Boot service made for testing CI/CD pipelines and deployments. Four other repos use it: see <a href="#related">Related</a>.
</p>

<p align="center">
  <img alt="Java" src="https://img.shields.io/badge/Java-orange?logo=openjdk&logoColor=white">
  <img alt="Spring Boot" src="https://img.shields.io/badge/Spring_Boot-6DB33F?logo=springboot&logoColor=white">
  <img alt="Gradle" src="https://img.shields.io/badge/Gradle-02303A?logo=gradle&logoColor=white">
</p>

<p align="center">
  <a href="#run-it">Run it</a> ·
  <a href="#branches">Branches</a> ·
  <a href="#pipeline">Pipeline</a> ·
  <a href="#helm-chart">Helm chart</a> ·
  <a href="#scope">Scope</a> ·
  <a href="AGENTS.md">For agents</a>
</p>

**Status:** working demo. It runs on your machine, and the default and `noauth` profiles need nothing else set up.

**Stack:** Java 17, Spring Boot 3.3, Spring Data JPA, Spring Security, H2, PostgreSQL, Gradle, Docker, Helm.

## What it shows

- **Four profiles from one build.** With no profile set it uses an in-memory H2 database and refuses `/api/**` calls without a valid token. With the `noauth` profile it uses the same database and allows all requests. With the `demo` profile it uses PostgreSQL and checks Keycloak tokens. See [Profiles](#profiles).
- **Roles from the token.** [`CustomJwtAuthenticationConverter`](src/main/java/com/mm/user/config/CustomJwtAuthenticationConverter.java) reads the client roles from the Keycloak token. [`UserController`](src/main/java/com/mm/user/controller/UserController.java) lets `api-viewer` and `api-editor` read, and only `api-editor` write.
- **A pipeline that publishes only from `main`, after an approval.** [`build-and-deploy.yml`](.github/workflows/build-and-deploy.yml) builds and tests on every push and pull request to `main`. Only a push to `main` pushes the Docker image and the Helm chart, and it waits for the repo owner's approval first.
- **A Helm chart and a Skaffold file.** The chart is in [`helm/`](helm/). [`skaffold.yaml`](skaffold.yaml) deploys local changes with it.

## Run it

You need Java 17 or above. The Gradle wrapper (`./gradlew`) is in the project, so you do not need Gradle installed.

```bash
./gradlew bootRun --args='--spring.profiles.active=noauth'
```

The app is at http://localhost:8080. It is a basic CRUD API under `/api/users`. The home page has a button that opens Swagger UI.

| Home page | Swagger UI |
| --- | --- |
| ![Home page of the service with a button that opens Swagger UI](.artifacts/index2.png) | ![Swagger UI listing the GET, PUT, DELETE and POST endpoints under /api/users](.artifacts/swagger.png) |

<details>
<summary><strong>Other Gradle commands</strong></summary>

```bash
./gradlew bootRun --args='--spring.profiles.active=demo'   # run with the demo profile
./gradlew bootRun --debug-jvm                               # run in debug mode
./gradlew build                                             # build the project and package it into a JAR
./gradlew test                                              # run the unit tests
./gradlew clean                                             # remove the build directory
./gradlew bootJar                                           # package the application as an executable JAR
./gradlew dependencies                                      # show the dependency tree
./gradlew clean build --refresh-dependencies                # refresh the Gradle dependencies
```

</details>

## Profiles

Set in [`application.yml`](src/main/resources/application.yml). `noauth` is set in [`DefaultSecurityConfig`](src/main/java/com/mm/user/config/DefaultSecurityConfig.java).

| Profile | Database | Authentication |
| --- | --- | --- |
| default | H2, in memory | `/api/**` needs a token. No token issuer is set, so every call is refused. |
| `noauth` | H2, in memory | Off. All requests are allowed. For local runs only. |
| `devenv` | PostgreSQL at `db-devenv-postgresql` | `/api/**` needs a token, but the file sets no token issuer. |
| `demo` | PostgreSQL, from `RDS_*` environment variables | Keycloak tokens (JWT), realm `demo-realm`. |

## Branches

| Branch | What it is |
| --- | --- |
| `main` | The current application. |
| `che` | Adds a devfile and IDE settings for Eclipse Che. |
| `optomised-v0.5` | `openjdk:17-jdk-slim` base image and a shorter workflow. |
| `optomised-v1` | Two stage Dockerfile. |
| `optomised-v2` | Distroless Java 17 runtime image. |
| `optomised-v3` | Gradle and Buildx caching in the workflow. |
| `optomised-v4` | GraalVM native image. |
| `gh-pages` | An early Helm chart repository. No longer used. |

## Pipeline

A GitHub Actions workflow, [`build-and-deploy.yml`](.github/workflows/build-and-deploy.yml), runs on pushes and pull requests to `main`:

1. **Build**: Gradle builds the JAR and runs the tests.
2. **Approval**: the run waits until the repo owner approves it.
3. **Docker**: a Docker image is built from the JAR and pushed to Docker Hub and Amazon ECR.
4. **Helm**: the chart in `helm/` is versioned, packaged and pushed to `oci://ghcr.io/mm-camelcase/helm-charts`.

A pull request runs step 1 only. Steps 3 and 4 publish, so steps 2 to 4 run only on a push to `main`.

## Helm chart

The chart package is not public. You need a token to pull it.

<details>
<summary><strong>Pull the chart from GitHub Packages with a token</strong></summary>

1. Create a Personal Access Token (PAT) with these permissions:
   - `read:packages`
   - `write:packages`
   - `delete:packages`
   - `repo` (if using private repositories)

2. Log in to the GitHub Container Registry with your PAT:

   ```bash
   helm registry login ghcr.io --username mm-camelcase --password <your-PAT>
   ```

3. View or install the chart:

   ```bash
   helm show chart oci://ghcr.io/mm-camelcase/helm-charts/user-service --devel
   ```

</details>

## Scope

- **A users API in four profiles.** The default and `noauth` profiles run with nothing else set up. The `demo` profile uses a PostgreSQL database and a Keycloak realm. The `devenv` profile asks for a token on `/api/**` and leaves the token issuer for you to set.
- **Tests on H2.** They run in the default set-up and need no outside service.
- **A Docker image and a Helm chart from the pipeline.** The chart is published as a private package, so pull it with a token.

## Work on it

```bash
make check
```

`make check` runs `./gradlew build`: it compiles the code, runs the tests and packages the JAR. It needs no Docker, Helm or cloud account. The build step of the pipeline runs the same Gradle command.

Coding agents: read [`AGENTS.md`](AGENTS.md) first. It has the commands, the layering rules and the rules for the pipeline.

## Related

Used by:

- [aws-infra-demo](https://github.com/mm-camelcase/aws-infra-demo): lists this image in its service versions. Its current tree has no ECS service for it.
- [k8s-devenv](https://github.com/mm-camelcase/k8s-devenv): installs the Helm chart and uses `skaffold.yaml` to deploy local changes.
- [k8s-remote-devenv](https://github.com/mm-camelcase/k8s-remote-devenv): uses the devfile on the [`che` branch](https://github.com/mm-camelcase/user-service/tree/che).
- [optimised-java](https://github.com/mm-camelcase/optimised-java): links to the Dockerfiles on the branches [`optomised-v1`](https://github.com/mm-camelcase/user-service/tree/optomised-v1), [`v2`](https://github.com/mm-camelcase/user-service/tree/optomised-v2), [`v3`](https://github.com/mm-camelcase/user-service/tree/optomised-v3) and [`v4`](https://github.com/mm-camelcase/user-service/tree/optomised-v4).

## Licence

[MIT](LICENSE)
