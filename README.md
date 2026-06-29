# Introduction to Spring Test

A small JUnit 5 suite covering three things every Spring Boot test author runs into:
context side-effects and how to contain them, supplying properties without files, and a
dependable shape for integration tests.

Earlier topics stay available under [`docs/`](docs). Everything here is under
`src/test/java/com/makumar/iep/testing`:

```bash
./mvnw test -Dtest=DirtyContextTest,InlinePropertyInjectionTest,NoteIntegrationTest,NoteRepositorySliceTest
```

## 1. Dirty context side-effects and `@DirtiesContext`

Spring doesn't build a fresh context for every test. It **caches** the context and reuses
it for any test that asks for the same configuration, which keeps a suite fast. The catch:
a singleton mutated by one test is still mutated when the next test reuses that context.
Tests then pass on their own but fail (or silently rely on each other) when run together.

`DirtyContextTest` shows both halves in one ordered class, using a `scratchpad` singleton
declared in a nested `@TestConfiguration`:

| Order | What it does | What it proves |
| ----- | ------------ | -------------- |
| 1 | writes `"dirty"` into the singleton | starts clean, then mutates shared state |
| 2 | reads the singleton | the `"dirty"` value **leaked** in from test 1 |
| 3 | writes `"temporary"`, annotated `@DirtiesContext(AFTER_METHOD)` | mutates, then evicts the context from the cache |
| 4 | reads the singleton | sees a **fresh** bean (`null`) &mdash; the leak is gone |

### Under the hood

The `TestContext` framework keys cached contexts on their configuration (the config
classes, active profiles, inlined properties, and so on). `@DirtiesContext` marks the
context for that key as no longer reusable:

- on a method (`AFTER_METHOD`/`BEFORE_METHOD`) it evicts around that single test,
- on a class (`AFTER_CLASS`, the default) it evicts once the class finishes.

The next test that needs that configuration gets a freshly built context. It fixes the
leak, but rebuilding is expensive, so reach for it only when a test genuinely mutates
shared state that you can't otherwise reset.

## 2. Inline test properties (no file)

`InlinePropertyInjectionTest` sets properties two ways, neither of which touches a file:

```java
@SpringBootTest(properties = {
        "app.inline.message=configured inline",
        "app.inline.retries=3"
})
@TestPropertySource(properties = "app.inline.source=test-property-source")
class InlinePropertyInjectionTest { ... }
```

Both feed the test's `Environment`. `@TestPropertySource` sits at the top of the property
precedence order, so it's the tool to override a value that already exists in
`application.properties` for one test only. The test reads the values back through
`@Value` and the `Environment` to prove they're present.

## 3. Integration test skeletons

Two reusable shapes, both on in-memory H2 and both using the standard JUnit 5 assertions
(`assertNotNull`, `assertEquals`, ...):

- **`NoteIntegrationTest`** &mdash; `@SpringBootTest` boots the whole application against the
  auto-configured H2 database, checks the context exposes the expected beans, and
  round-trips a `Note` through the repository.
- **`NoteRepositorySliceTest`** &mdash; `@DataJpaTest` loads only the JPA slice, swaps in an
  embedded database, and rolls back after each test, so methods stay isolated with no
  manual cleanup.

Reach for the slice test when you only need the persistence layer (it's lighter and
self-cleaning); reach for the full `@SpringBootTest` when you want to verify the
application wires together as a whole.

## Files

| File | Role |
| ---- | ---- |
| `DirtyContextTest` | context leakage and the `@DirtiesContext` fix |
| `InlinePropertyInjectionTest` | inline properties via `@SpringBootTest` and `@TestPropertySource` |
| `NoteIntegrationTest` | full-context integration template on H2 |
| `NoteRepositorySliceTest` | `@DataJpaTest` persistence slice template |
