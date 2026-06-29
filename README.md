# Inversion of Control and Dependency Injection

This branch pokes at three corners of Spring's container that trip people up:

1. whether a bean is matched by the interface or the implementation type,
2. why `@Autowired` on a `final` field doesn't work, and
3. how to pick the right bean among several without reaching for `@Qualifier`.

Everything here lives under `com.makumar.iep.ioc`. The claims below are backed by the
tests in `src/test/java/com/makumar/iep/ioc` &mdash; run them with:

```bash
./mvnw test -Dtest=InterfaceVsImplementationTest,FinalFieldInjectionTest,QualifierFreeInjectionTest
```

## 1. Interface vs. implementation as the bean type

`Foo` is an interface; `DefaultFoo` implements it. A `@Bean` method can declare either
type as its return type:

```java
@Bean
Foo foo() {                 // declared as the interface
    return new DefaultFoo("from-interface");
}

@Bean
DefaultFoo foo() {          // declared as the implementation
    return new DefaultFoo("from-impl");
}
```

The choice matters because **the container indexes a `@Bean` method by its declared
return type**, not by the runtime type of whatever the method happens to return. The
runtime type only enters the picture once the bean has actually been created.

`InterfaceVsImplementationTest` nails this down:

- Declared as `Foo`, the bean is found by `Foo` but a lookup that forbids eager
  initialisation (`getBeanNamesForType(DefaultFoo.class, true, false)`) finds **nothing**
  until the singleton exists. Force the bean to be created and the very same lookup
  suddenly reports it. So a by-implementation lookup can return different answers
  depending on whether the bean has been instantiated yet &mdash; that's the "strange
  behaviour".
- Declared as `DefaultFoo`, the bean is found by **both** `Foo` and `DefaultFoo`, even
  before it is instantiated, because the declared type already carries that information.

### Injecting by a type that differs from the declaration

When a consumer asks for `DefaultFoo` while the provider is declared as `Foo`, the
context still starts. Autowiring is allowed to initialise candidate beans to discover
their real type, so by the time the dependency is resolved the container knows the bean
is really a `DefaultFoo`. The mismatch only bites in two situations:

- pure type introspection that forbids eager init (the lookup above), and
- ordering-sensitive wiring where the provider hasn't been created yet.

**Takeaway:** declare `@Bean` methods with the type you want callers to depend on
(almost always the interface), and inject that same type. Relying on the container to
match a concrete type against an interface-typed declaration works by accident, not by
contract.

## 2. `@Autowired` on a `final` field

This does not compile:

```java
@Autowired
private final Foo foo;   // error: variable foo might not have been initialized
```

A blank `final` field must be assigned during construction, and the compiler enforces
that before Spring ever runs. Field injection works the other way around: Spring builds
the object first and then reflects into the field to set it. Those two requirements are
in direct conflict, so the language rejects it up front.

The fix isn't a trick, it's the recommended style anyway &mdash; **constructor
injection**, which assigns the `final` field exactly once while the object is being
built:

```java
@Service
public class FooReporter {

    private final Foo foo;

    public FooReporter(Foo foo) {   // Spring supplies the dependency here
        this.foo = foo;
    }
}
```

`FinalFieldInjectionTest` loads the application and asserts that `FooReporter` comes back
fully wired, proving the `final` field was populated through the constructor.

## 3. Choosing a bean without `@Qualifier`

`FooConfiguration` registers two `Foo` beans, `foo` (marked `@Primary`) and
`reportingFoo`. There are two qualifier-free ways to disambiguate, and `QualifierFreeInjectionTest`
shows they follow a strict order of precedence:

| Situation | What the container does | Result |
| --------- | ----------------------- | ------ |
| Several candidates, one is `@Primary`, injection-point name matches nothing | picks the primary | `primary` |
| Several candidates, **no** primary, injection-point name matches a bean | falls back to the name | matched bean |
| Several candidates, one is `@Primary`, **and** the name matches a different bean | primary is checked first | `primary` |

The last row is the subtle one: **`@Primary` is resolved before the bean-name fallback**,
so a matching name cannot override a primary. Name-based selection is only effective when
no candidate is primary &mdash; otherwise you need `@Qualifier` (or a more specific type).

Name matching also depends on parameter names surviving compilation. The Spring Boot
parent POM compiles with `-parameters`, so a constructor argument or `@Bean` method
parameter named `reportingFoo` is enough to target the bean of that name.

## Files

| File | Role |
| ---- | ---- |
| `Foo`, `DefaultFoo` | the interface and its implementation |
| `FooConfiguration` | declares the two `Foo` beans (one `@Primary`) |
| `FooReporter` | constructor injection into a `final` field |
| `InterfaceVsImplementationTest` | interface-vs-implementation matching behaviour |
| `FinalFieldInjectionTest` | `final` field populated via the constructor |
| `QualifierFreeInjectionTest` | `@Primary` vs bean-name precedence |
