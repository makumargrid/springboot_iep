package com.makumar.iep.ioc;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Picking the right bean among several of the same type, without ever writing
 * {@code @Qualifier}. There are two levers&mdash;{@code @Primary} and bean-name
 * matching&mdash;and they are not equal: the container looks for a primary first and only
 * falls back to the name when there isn't one.
 *
 * <p>Each scenario resolves its dependency through a {@code @Bean} method parameter,
 * which is a normal injection point and follows the same rules as a constructor argument.
 * The parameter name matters, so these rely on the {@code -parameters} compiler flag that
 * the Spring Boot parent POM switches on.
 */
class QualifierFreeInjectionTest {

    @Test
    void primaryIsChosenWhenTheInjectionPointNameMatchesNothing() {
        new ApplicationContextRunner()
                .withUserConfiguration(PrimaryConfig.class)
                .run(context -> assertThat(context.getBean("selected")).isEqualTo("primary"));
    }

    @Test
    void beanNameBreaksTheTieWhenNoCandidateIsPrimary() {
        new ApplicationContextRunner()
                .withUserConfiguration(ByNameConfig.class)
                .run(context -> assertThat(context.getBean("selected")).isEqualTo("reporting"));
    }

    @Test
    void primaryOutranksAMatchingBeanName() {
        new ApplicationContextRunner()
                .withUserConfiguration(PrimaryOutranksNameConfig.class)
                .run(context -> assertThat(context.getBean("selected")).isEqualTo("primary"));
    }

    @Configuration
    static class PrimaryConfig {
        @Bean
        @Primary
        Foo foo() {
            return new DefaultFoo("primary");
        }

        @Bean
        Foo reportingFoo() {
            return new DefaultFoo("reporting");
        }

        @Bean
        String selected(Foo unrelatedName) {
            return unrelatedName.message();
        }
    }

    @Configuration
    static class ByNameConfig {
        @Bean
        Foo reportingFoo() {
            return new DefaultFoo("reporting");
        }

        @Bean
        Foo auditFoo() {
            return new DefaultFoo("audit");
        }

        @Bean
        String selected(Foo reportingFoo) {
            return reportingFoo.message();
        }
    }

    @Configuration
    static class PrimaryOutranksNameConfig {
        @Bean
        @Primary
        Foo foo() {
            return new DefaultFoo("primary");
        }

        @Bean
        Foo reportingFoo() {
            return new DefaultFoo("reporting");
        }

        @Bean
        String selected(Foo reportingFoo) {
            return reportingFoo.message();
        }
    }
}
