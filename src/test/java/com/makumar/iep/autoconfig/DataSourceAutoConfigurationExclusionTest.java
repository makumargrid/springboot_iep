package com.makumar.iep.autoconfig;

import javax.sql.DataSource;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Shows the autoconfiguration engine deciding whether a {@link DataSource} exists, and the
 * two supported ways of vetoing that decision. Each scenario runs a tiny
 * {@code @EnableAutoConfiguration} context in isolation so the assertions don't disturb
 * the real application (whose JPA layer genuinely needs the datasource).
 *
 * <p>Excluding only {@code DataSourceAutoConfiguration} is safe here: the persistence
 * autoconfigurations are conditional on a datasource and simply back off when it's gone,
 * rather than failing the context.
 */
class DataSourceAutoConfigurationExclusionTest {

    private final ApplicationContextRunner runner =
            new ApplicationContextRunner().withUserConfiguration(FullAutoConfiguration.class);

    @Test
    void dataSourceIsAutoConfiguredByDefault() {
        runner.run(context -> assertThat(context).hasSingleBean(DataSource.class));
    }

    @Test
    void excludingViaTheAnnotationRemovesTheDataSource() {
        new ApplicationContextRunner()
                .withUserConfiguration(ExcludeViaAnnotation.class)
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context).doesNotHaveBean(DataSource.class);
                });
    }

    @Test
    void excludingViaThePropertyRemovesTheDataSource() {
        runner
                .withPropertyValues("spring.autoconfigure.exclude="
                        + "org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration")
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context).doesNotHaveBean(DataSource.class);
                });
    }

    @Configuration(proxyBeanMethods = false)
    @EnableAutoConfiguration
    static class FullAutoConfiguration {
    }

    @Configuration(proxyBeanMethods = false)
    @EnableAutoConfiguration(exclude = DataSourceAutoConfiguration.class)
    static class ExcludeViaAnnotation {
    }
}
