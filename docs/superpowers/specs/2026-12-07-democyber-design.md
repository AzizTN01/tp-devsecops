# democyber: design

## Intent
One small project covering TP1 to TP4 of the DevSecOps course, for a grade. The teacher looks at the work directly and in a live demo.

## Goals
- A Spring Boot app, `democyber`, that manages a list of security incidents.
- A GitHub Actions pipeline with tests, Gitleaks, SonarCloud, Trivy and a Docker Hub push.
- Monitoring with Prometheus and Grafana through Docker Compose.
- Code simple enough for the student to explain line by line.

## Non-goals
- Login, database, cloud hosting.
- Screenshots, staged failure history, or a screenshot report.

## Anti-goals
- A pipeline that looks green because a check cannot fail.
- A demo that needs many manual steps to start.
- Real secrets in the repository.

## Approaches
1. **Stage by stage in TP order.** Real history and evidence at each step, but slower.
2. **Everything at once.** Working demo sooner, but the history does not show progression.

**Chosen: 2**, by the student, because the work is seen directly and no evidence is needed.

## Constraints
- macOS on Apple Silicon (arm64), 8 GB of memory. The published image must run there, so it is built for both amd64 and arm64.
- Accounts: GitHub, Docker Hub, SonarCloud. The student creates them and types all tokens.
- Nothing is pushed or published without the student's go-ahead.

## Design
Everything below is the builder's proposal unless the student already chose it.

### App
- Java 21, Maven, a currently supported Spring Boot release. Package `com.example.democyber`.
- An incident has an id, a title (required, at most 120 characters), a severity (LOW, MEDIUM, HIGH) and a status (OPEN, CLOSED).
- `GET /api/incidents`, `POST /api/incidents` (201, or 400 for invalid input), `PATCH /api/incidents/{id}/close` (200, or 404 for an unknown id).
- `/` serves one page, in French, to add, list and close incidents. User text is inserted as text, never as HTML.
- Data lives in memory, safe for concurrent requests, and is lost on restart.
- Tests cover the list logic and the API, with JaCoCo coverage sent to SonarCloud.
- Actuator exposes only `health` and `prometheus`, not `*` as in TP4.
- No authentication, so the app is for local use only.

### Docker
- Multi-stage `Dockerfile`, Java 21 runtime image, non-root user.

### Pipeline (`.github/workflows/ci.yml`)
Runs on push and pull request to `main`, in this order:
1. Gitleaks on the full history, report uploaded as an artifact even when it fails.
2. Maven build and tests.
3. SonarCloud analysis, waiting for the Quality Gate.
4. Docker build, then a smoke test that fails the run if the app does not answer (TP2's `|| echo` hides failures).
5. Trivy, failing on CRITICAL and HIGH, report uploaded as an artifact.
6. Push to Docker Hub, only on push to `main`.

- Use current maintained actions, pinned to commit SHAs checked against the official repositories.
- Secrets: `DOCKERHUB_USERNAME`, `DOCKERHUB_TOKEN`, `SONAR_TOKEN`, `SONAR_ORGANIZATION`, `SONAR_PROJECT_KEY`.
- SonarCloud "Automatic Analysis" must be turned off for the project.
- If Trivy fails, update the base image or libraries. Any ignored finding is listed with its reason.

### Monitoring (`monitoring/`)
- One `docker compose up` starts the app, Prometheus and Grafana, so Prometheus scrapes the app by service name.
- Ports, on 127.0.0.1 only: app 8080, Prometheus 9090, Grafana 3001.
- The Prometheus data source is configured automatically.
- Dashboard 11378 is imported once by hand, as in TP4, and kept in a volume.
- The Grafana password comes from a local `.env` file that Git ignores.

### Guide (`README.md`, in French)
- How to set up accounts and secrets, run the project and give the demo.
- Short answers to the questions asked in TP2 and TP3. Results that depend on a real run (Sonar ratings, image size) are filled in only from that run.
- An optional demo of Gitleaks catching a fake secret on a throwaway branch.

## Done when
- Tests pass, and the app and monitoring run locally with Grafana showing data.
- After the student adds the secrets and approves the push, the pipeline is green on GitHub and the image can be pulled from Docker Hub.

## Left to the builder
Exact versions, file and class layout, page styling.
