# Autoconfiguration

Spring Boot decides at startup which configurations to apply based on what's on the
classpath, what beans already exist, and what properties are set. This branch is about
*seeing* those decisions and *overriding* them.

Earlier topics stay available under [`docs/`](docs). The exclusion behaviour is verified
by `DataSourceAutoConfigurationExclusionTest`:

```bash
./mvnw test -Dtest=DataSourceAutoConfigurationExclusionTest
```

## 1. Reading the Conditions Evaluation Report

Two equivalent switches turn on the report:

```bash
./mvnw spring-boot:run -Dspring-boot.run.arguments=--debug   # launch flag
# or set in any property source:
debug=true
```

On startup you then get a **CONDITIONS EVALUATION REPORT** split into four parts:

- **Positive matches** &mdash; autoconfigurations that were applied, and *why*.
- **Negative matches** &mdash; autoconfigurations that were skipped, and which condition failed.
- **Exclusions** &mdash; anything you explicitly excluded (see section 2).
- **Unconditional classes** &mdash; configurations that always apply.

### What a DataSource match looks like

This is the real excerpt for our app (H2 on the classpath, no explicit URL):

```text
   DataSourceAutoConfiguration matched:
      - @ConditionalOnClass found required classes 'javax.sql.DataSource',
        'org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType' (OnClassCondition)
      - @ConditionalOnMissingBean (types: io.r2dbc.spi.ConnectionFactory; ...) did not find any beans (OnBeanCondition)

   DataSourceConfiguration.Hikari matched:
      - @ConditionalOnClass found required class 'com.zaxxer.hikari.HikariDataSource' (OnClassCondition)
      - @ConditionalOnProperty (spring.datasource.type=com.zaxxer.hikari.HikariDataSource) matched (OnPropertyCondition)
      - @ConditionalOnMissingBean (types: javax.sql.DataSource; ...) did not find any beans (OnBeanCondition)
```

Read that as: *the JDBC classes are present, no R2DBC connection factory exists, Hikari is
on the classpath, and no `DataSource` has been defined yet* &mdash; so Boot builds a
Hikari-pooled `DataSource`. If you ever wonder "why did/didn't I get a DataSource?", this
is exactly where the answer is.

### What a Tomcat match looks like

```text
   ServletWebServerFactoryAutoConfiguration matched:
      - @ConditionalOnClass found required class 'jakarta.servlet.ServletRequest' (OnClassCondition)
      - found 'session' scope (OnWebApplicationCondition)
```

The servlet API on the classpath plus a servlet web application is what gives you the
embedded Tomcat factory. Swap the web starter for `spring-boot-starter-webflux` and this
block moves to the negative matches, replaced by the reactive (Netty) equivalent.

### What to look for when debugging

| You see... | It means... |
| ---------- | ----------- |
| your autoconfig under **Positive matches** | it ran; check the listed conditions to confirm *why* |
| it under **Negative matches** | read the single failing condition &mdash; usually a missing class (`OnClassCondition`), a missing or already-present bean (`OnBeanCondition`), or an unset property (`OnPropertyCondition`) |
| `OnClassCondition` failing | a dependency is missing from the classpath |
| `OnBeanCondition` (`@ConditionalOnMissingBean`) backing off | you (or another autoconfig) already defined that bean |
| it under **Exclusions** | you turned it off on purpose |

## 2. Disabling an autoconfiguration

`DataSourceAutoConfigurationExclusionTest` shows the default and both overrides, each in an
isolated `@EnableAutoConfiguration` context so the real application (which needs its
datasource for JPA) is left alone.

### a. Via the annotation

```java
@SpringBootApplication(exclude = DataSourceAutoConfiguration.class)
public class SomeApplication { ... }
```

In the test this is expressed with the underlying `@EnableAutoConfiguration(exclude = ...)`,
and the resulting context has **no** `DataSource` bean. Notably the context still starts:
the JPA autoconfigurations are conditional on a datasource and quietly back off rather than
failing.

### b. Via a property

```properties
spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration
```

Same effect, no recompilation, and it can be supplied per environment. The `noauto`
profile (`application-noauto.properties`) uses this approach to switch off the datasource
and the two persistence autoconfigurations together:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=noauto
```

The app boots with no database wiring at all &mdash; handy for confirming an
autoconfiguration really was the thing pulling a bean in.

> One caveat the test pins down: `spring.autoconfigure.exclude` is honoured by the real
> `@EnableAutoConfiguration` import. It is **not** applied when you register an
> autoconfiguration directly through `ApplicationContextRunner.withConfiguration(
> AutoConfigurations.of(...))`, because that bypasses the import selector. Use the
> annotation form (or a real Boot context) when you want to test the property.

## Files

| File | Role |
| ---- | ---- |
| `DataSourceAutoConfigurationExclusionTest` | default presence + annotation and property exclusion |
| `application-noauto.properties` | a profile that disables persistence autoconfiguration |
