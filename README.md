# GitHub Proxy API

Recruitment task – simple REST API acting as a proxy to GitHub API.

The application exposes a single endpoint that returns GitHub repositories for a given user, excluding forked repositories, together with branch information.

---

## Tech stack
- Java 25
- Spring Boot 4
- Spring MVC
- Maven

Constraints from the task:
- no WebFlux
- no DTO / DDD / Hexagonal architecture
- minimal data structures (`Map<String, Object>`)
- application works as a proxy to GitHub API
- integration tests only

---

## Endpoint

### GET /users/{username}

Returns all repositories of a GitHub user that are **not forks**.

For each repository:
- `repositoryName`
- `ownerLogin`
- `branches`
    - `name`
    - `lastCommitSha`

Example response:
```json
[
  {
    "repositoryName": "example-repo",
    "ownerLogin": "octocat",
    "branches": [
      {
        "name": "main",
        "lastCommitSha": "abc123"
      }
    ]
  }
]
Error handling
If the GitHub user does not exist, the API returns 404 in the following format:

json
Skopiuj kod
{
  "status": 404,
  "message": "User not found"
}
Configuration
GitHub base URL is configurable via application.properties:

properties
Skopiuj kod
github.base-url=https://api.github.com
Running the application
bash
Skopiuj kod
./mvnw spring-boot:run
The application starts on port 8080.

Example request:

bash
Skopiuj kod
curl http://localhost:8080/users/octocat
Tests
The project contains integration tests only, implemented with WireMock.

Test scenarios:

happy path (valid user, repositories and branches returned)

filtering out forked repositories

user not found (404)

Run tests:

bash
Skopiuj kod
./mvnw test
Project structure
The application follows a simple layered structure:

Controller → Service → Client

