package com.makumar.iep.ioc;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * {@link FooReporter} keeps its dependency in a {@code final} field. The only way that
 * compiles and runs is constructor injection, which is exactly what we verify here.
 */
@SpringBootTest
class FinalFieldInjectionTest {

    @Autowired
    private FooReporter fooReporter;

    @Test
    void constructorInjectionPopulatesTheFinalField() {
        assertThat(fooReporter).isNotNull();
        assertThat(fooReporter.report()).isEqualTo("foo says: primary");
    }
}
