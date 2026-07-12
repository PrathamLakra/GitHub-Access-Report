# GitHub Access Report Service

A Spring Boot service that generates a report of user access to repositories within a GitHub organization.

## Features
- Authenticates with GitHub using Personal Access Token (PAT)
- Fetches all repositories for the organization
- Retrieves collaborators and their permissions for each repo
- Aggregates data into user-centric view: users and their accessible repos with permissions
- Exposes REST API endpoint
- Uses reactive programming (WebFlux) for efficient parallel API calls
- Supports scale for 100+ repos and 1000+ users

## Prerequisites
- Java 25+
- Maven
- GitHub Personal Access Token with `read:org` and `repo` scopes (at minimum)

## How to Run

1. Clone the repository:
   ```
   git clone <your-repo-url>
   cd github-access-report
   ```

2. Set environment variable for GitHub token:
   ```
   export GITHUB_TOKEN=ghp_yourtokenhere
   # Or set GITHUB_ORG if default needed
   ```

3. Build and run:
   ```
   mvn clean spring-boot:run
   ```

Or build JAR:
   ```
   mvn clean package
   java -jar target/github-access-report-0.0.1-SNAPSHOT.jar
   ```

## API Endpoint

**GET** `/api/access-report?org={organization-name}`

Example:
```
curl -X GET "http://localhost:8080/api/access-report?org=myorg" 
```

Response example:
```json
[
  {
    "username": "user1",
    "repositories": [
      {"repository": "repo1", "permission": "admin"},
      {"repository": "repo2", "permission": "write"}
    ]
  }
]
```

## Authentication Configuration
- Use `GITHUB_TOKEN` environment variable or set in `application.properties`
- Create PAT at https://github.com/settings/tokens with scopes: `repo`, `read:org`

## Assumptions & Design Decisions
- Uses GitHub REST API v3
- Focuses on direct collaborators (does not expand teams for simplicity; can be extended)
- Reactive WebClient for non-blocking, parallel fetches to handle scale
- Pagination not fully implemented (assumes <100 repos per page; extend for larger)
- Error handling basic; production would add more retries, circuit breakers
- No caching; for production, consider Redis for frequent reports
- JSON output structured for easy consumption

## Deployment
- Deploy as JAR to any Java hosting (Heroku, AWS, etc.)
- Use Docker for containerization (add Dockerfile if needed)
- Set secrets securely (e.g., GitHub Actions secrets, env vars)

## Tech Stack
- Spring Boot 3.3
- WebFlux (Reactive)
- Lombok
- Jackson
- OkHttp (optional)

For improvements: Add pagination, team support, export to CSV, etc.