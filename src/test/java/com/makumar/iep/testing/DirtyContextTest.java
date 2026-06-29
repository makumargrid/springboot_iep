package com.makumar.iep.testing;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.annotation.DirtiesContext.MethodMode;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * One class that both reproduces a context side-effect and fixes it.
 *
 * <p>Spring caches a context and reuses it across tests that share the same configuration.
 * That makes the suite fast, but it also means a singleton mutated in one test is still
 * mutated in the next. Methods are ordered so the leak (tests 1 &rarr; 2) and the fix
 * (tests 3 &rarr; 4) are observable in sequence.
 *
 * <p>The {@code scratchpad} bean is declared in a nested {@link TestConfiguration}, so this
 * class gets its own cached context and can't disturb the rest of the suite.
 */
@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class DirtyContextTest {

    @Autowired
    private Scratchpad scratchpad;

    @Test
    @Order(1)
    void firstTestDirtiesTheSharedSingleton() {
        assertNull(scratchpad.getValue(), "expected a clean bean to start with");
        scratchpad.setValue("dirty");
        assertEquals("dirty", scratchpad.getValue());
    }

    @Test
    @Order(2)
    void secondTestInheritsTheLeakedState() {
        // Same cached context, same singleton instance: the value the previous test wrote
        // is still here. This is the side-effect that makes tests pass alone but fail in a
        // suite (or quietly depend on each other).
        assertEquals("dirty", scratchpad.getValue());
    }

    @Test
    @Order(3)
    @DirtiesContext(methodMode = MethodMode.AFTER_METHOD)
    void thirdTestMutatesButMarksTheContextDirtyAfterwards() {
        scratchpad.setValue("temporary");
        assertEquals("temporary", scratchpad.getValue());
        // @DirtiesContext(AFTER_METHOD) evicts this context from the cache once the method
        // finishes, forcing a rebuild for whatever runs next.
    }

    @Test
    @Order(4)
    void fourthTestGetsAFreshContext() {
        // Because the previous method dirtied the context, a brand-new Scratchpad is
        // injected here - the leak is gone.
        assertNull(scratchpad.getValue());
    }

    @TestConfiguration
    static class ScratchpadConfiguration {

        @Bean
        Scratchpad scratchpad() {
            return new Scratchpad();
        }
    }

    static class Scratchpad {

        private String value;

        String getValue() {
            return value;
        }

        void setValue(String value) {
            this.value = value;
        }
    }
}
