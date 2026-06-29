package com.makumar.iep.testing;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Two ways to feed configuration to a test without ever touching a {@code .properties} or
 * {@code .yml} file. Both sets of values exist only for the lifetime of this test's
 * context.
 *
 * <ul>
 *   <li>{@code @SpringBootTest(properties = ...)} adds them to the environment, and</li>
 *   <li>{@code @TestPropertySource(properties = ...)} does the same with the highest
 *       precedence, which is handy for overriding a real property just for a test.</li>
 * </ul>
 */
@SpringBootTest(properties = {
        "app.inline.message=configured inline",
        "app.inline.retries=3"
})
@TestPropertySource(properties = "app.inline.source=test-property-source")
class InlinePropertyInjectionTest {

    @Value("${app.inline.message}")
    private String message;

    @Value("${app.inline.retries}")
    private int retries;

    @Autowired
    private Environment environment;

    @Test
    void springBootTestPropertiesAreInjected() {
        assertEquals("configured inline", message);
        assertEquals(3, retries);
        assertEquals(3, environment.getProperty("app.inline.retries", Integer.class));
    }

    @Test
    void testPropertySourceValuesAreInjected() {
        assertEquals("test-property-source", environment.getProperty("app.inline.source"));
    }
}
