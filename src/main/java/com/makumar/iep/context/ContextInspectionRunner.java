package com.makumar.iep.context;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Prints a snapshot of the context at startup: first the active properties, then the
 * registered bean names in alphabetical order.
 *
 * <p>Note that this dumps <em>every</em> property the environment can see, which includes
 * OS environment variables and system properties. That is handy while learning but should
 * never be wired into a real application as-is, since it can leak secrets into the logs.
 */
@Component
public class ContextInspectionRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(ContextInspectionRunner.class);

    private final ContextInspector inspector;

    public ContextInspectionRunner(ContextInspector inspector) {
        this.inspector = inspector;
    }

    @Override
    public void run(String... args) {
        log.info("=== Active environment properties ===");
        inspector.activeProperties().forEach((name, value) -> log.info("{} = {}", name, value));

        log.info("=== Registered beans (alphabetical) ===");
        inspector.beanNames().forEach(name -> log.info("{}", name));
    }
}
