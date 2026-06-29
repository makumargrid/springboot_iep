# springboot-iep

A set of hands-on exercises that work through the core building blocks of Spring and
Spring Boot. Each topic is explored on its own branch so the history reads as a
progression rather than one large drop of code.

The branches are cumulative: every branch starts from the previous one, so the final
branch contains all of the earlier work plus its own.

## Stack

- Java 17
- Spring Boot 3.3.x
- Maven (wrapper included &mdash; no local Maven install required)

## Branches

| Branch | Topic |
| ------ | ----- |
| `main` | Baseline skeleton (this branch) |
| `inversion-of-control-and-dependency-injection` | IoC container behaviour and dependency injection edge cases |
| `application-context-configuration` | Profiles, SpEL, `@ConfigurationProperties`, environment inspection |
| `autoconfiguration` | Reading the conditions report and excluding auto-configurations |
| `introduction-to-spring-test` | Context caching, `@DirtiesContext`, inline properties, integration tests |

Each branch carries its own `README.md` covering only that topic. Earlier topics are
kept under `docs/` so the latest branch still documents everything that came before it.

## Running

```bash
# run the application
./mvnw spring-boot:run

# run the tests
./mvnw test
```

## Prerequisites

- A JDK 17 (or newer) on the `PATH`.
- Docker is only needed on the `application-context-configuration` branch and later, to
  start the PostgreSQL instance used by the `dev` profile.
