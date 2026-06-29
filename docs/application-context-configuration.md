# Application Context Configuration

This branch is about feeding configuration into the context the right way: per-environment
datasources driven by profiles, a SpEL expression that turns a string into an array,
type-safe date/time properties, and a runner that reports what the context ended up with.

Earlier topics stay available under [`docs/`](docs). Code for this one lives under
`com.makumar.iep.context`. Run its tests with:

```bash
./mvnw test -Dtest=LocalProfileDataSourceTest,HyphenatedItemsTest,SchedulePropertiesTest,ContextInspectorTest
```

## 1. One datasource per profile

Three profiles, three ways of pointing at a database. Only the matching
`application-<profile>.properties` is layered on top of the shared `application.properties`.

### `local` &mdash; embedded H2

Nothing to install. The database lives in memory for the life of the JVM.

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

`LocalProfileDataSourceTest` activates this profile, checks the connection really is H2
(`DatabaseProductName == "H2"`), and round-trips a `Note` through the repository.

### `dev` &mdash; PostgreSQL in Docker

A `docker-compose.yml` ships a PostgreSQL instance. It is published on **5544** (not the
default 5432) so it doesn't collide with any PostgreSQL already installed on the machine.

```bash
docker compose up -d                                   # start PostgreSQL
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev  # connect to it
docker compose down                                    # stop it (data is kept in a volume)
```

With `ddl-auto=update` the app creates the `notes` table on first start.

### `prod` &mdash; everything from the environment

The production profile holds no credentials. Each value is a placeholder resolved from
the environment at startup, and a missing variable fails fast:

```properties
spring.datasource.url=${JDBC_DATABASE_URL}
spring.datasource.username=${JDBC_DATABASE_USERNAME}
spring.datasource.password=${JDBC_DATABASE_PASSWORD}
```

```bash
JDBC_DATABASE_URL=jdbc:postgresql://db.internal:5432/iep \
JDBC_DATABASE_USERNAME=iep \
JDBC_DATABASE_PASSWORD=*** \
java -jar target/springboot-iep-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
```

## 2. Splitting a property into an array with SpEL

`HyphenatedItems` turns a single hyphen-delimited property into a `String[]`:

```java
public HyphenatedItems(@Value("#{'${app.items}'.split('-')}") String[] items) { ... }
```

The placeholder `${app.items}` is substituted first, leaving the SpEL expression
`'ledger-cache-scheduler'.split('-')`, which evaluates to the array. `HyphenatedItemsTest`
asserts the property `app.items=ledger-cache-scheduler` arrives as
`["ledger", "cache", "scheduler"]`.

## 3. Binding several date/time formats

`ScheduleProperties` (`@ConfigurationProperties(prefix = "app.schedule")`) maps four
properties into `LocalDate` / `LocalDateTime`:

| Property | Value | Type | How it's parsed |
| -------- | ----- | ---- | --------------- |
| `release-date` | `2026-01-15` | `LocalDate` | ISO, no annotation needed |
| `review-date` | `15/01/2026` | `LocalDate` | `@DateTimeFormat(pattern = "dd/MM/yyyy")` |
| `maintenance-window` | `2026-01-15T09:30:00` | `LocalDateTime` | ISO, no annotation needed |
| `cutoff` | `2026-01-15 09:30` | `LocalDateTime` | `@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")` |

Spring Boot's binder reads ISO-8601 out of the box; `@DateTimeFormat` is what lets the
non-ISO values bind. `SchedulePropertiesTest` verifies all four. The class is discovered
through `@ConfigurationPropertiesScan` on the application.

## 4. Inspecting the context at startup

`ContextInspectionRunner` is a `CommandLineRunner` that, once the context is up, logs:

1. every property currently visible through the `Environment`, then
2. all registered bean names in alphabetical order.

The gathering logic sits in `ContextInspector`, which returns plain collections so it can
be asserted in `ContextInspectorTest` rather than scraping log output.

> The runner deliberately prints **all** environment properties, which includes OS
> environment variables and system properties. That's useful for learning but would leak
> secrets in a real deployment, so treat it as a diagnostic, not production code.

## Files

| File | Role |
| ---- | ---- |
| `application-local/dev/prod.properties` | per-profile datasource configuration |
| `docker-compose.yml` | PostgreSQL for the `dev` profile |
| `Note`, `NoteRepository` | a tiny entity to exercise the datasource |
| `HyphenatedItems` | SpEL string-to-array parsing |
| `ScheduleProperties` | date/time `@ConfigurationProperties` binding |
| `ContextInspector`, `ContextInspectionRunner` | environment and bean reporting |
