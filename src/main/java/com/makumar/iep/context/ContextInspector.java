package com.makumar.iep.context;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.context.ApplicationContext;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.EnumerablePropertySource;
import org.springframework.core.env.PropertySource;
import org.springframework.stereotype.Component;

/**
 * Reads back what the running context is made of: the properties the {@link
 * ConfigurableEnvironment} currently exposes, and the names of every registered bean.
 *
 * <p>Gathering and printing are kept apart on purpose. This class returns plain
 * collections so it can be asserted on directly in a test, while {@link
 * ContextInspectionRunner} owns the actual console output.
 */
@Component
public class ContextInspector {

    private final ConfigurableEnvironment environment;
    private final ApplicationContext applicationContext;

    public ContextInspector(ConfigurableEnvironment environment, ApplicationContext applicationContext) {
        this.environment = environment;
        this.applicationContext = applicationContext;
    }

    /**
     * Every property name visible through an enumerable source, mapped to its effective
     * value. Earlier sources win, which is what {@link ConfigurableEnvironment#getProperty}
     * already resolves, so the value reflects normal property precedence. The map is
     * sorted by key for readability.
     */
    public Map<String, String> activeProperties() {
        Map<String, String> resolved = new TreeMap<>();
        for (PropertySource<?> source : environment.getPropertySources()) {
            if (source instanceof EnumerablePropertySource<?> enumerable) {
                for (String name : enumerable.getPropertyNames()) {
                    resolved.computeIfAbsent(name, environment::getProperty);
                }
            }
        }
        return resolved;
    }

    /** All registered bean definition names, sorted alphabetically. */
    public List<String> beanNames() {
        String[] names = applicationContext.getBeanDefinitionNames();
        List<String> sorted = Arrays.asList(names);
        sorted.sort(String::compareTo);
        return sorted;
    }
}
