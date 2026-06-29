package com.makumar.iep.ioc;

import org.springframework.stereotype.Service;

/**
 * Holds its dependency in a {@code final} field populated through the constructor.
 *
 * <p>This is the pattern to reach for when a field needs to be {@code final}. The
 * dependency is supplied while the object is being built, so the field can be assigned
 * exactly once and never reassigned. Field injection ({@code @Autowired} on the field)
 * cannot do this: it works by reflecting on an already-constructed instance and writing
 * into the field afterwards, which a {@code final} field does not allow.
 *
 * <p>Two {@code Foo} beans exist, so this single-argument constructor would normally be
 * ambiguous. It resolves cleanly because {@code FooConfiguration#foo()} is
 * {@code @Primary}.
 */
@Service
public class FooReporter {

    private final Foo foo;

    public FooReporter(Foo foo) {
        this.foo = foo;
    }

    public String report() {
        return "foo says: " + foo.message();
    }
}
