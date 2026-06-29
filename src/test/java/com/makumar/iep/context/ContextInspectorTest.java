package com.makumar.iep.context;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class ContextInspectorTest {

    @Autowired
    private ContextInspector inspector;

    @Test
    void exposesPropertiesFromTheEnvironment() {
        assertThat(inspector.activeProperties())
                .containsKeys("spring.application.name", "app.items");
    }

    @Test
    void listsRegisteredBeanNamesAlphabetically() {
        List<String> names = inspector.beanNames();

        assertThat(names).contains("contextInspector", "hyphenatedItems", "noteRepository");
        assertThat(names).isSorted();
    }
}
