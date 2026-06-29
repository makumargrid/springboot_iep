package com.makumar.iep.ioc;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.NoSuchBeanDefinitionException;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/**
 * Pins down how a {@code @Bean} method's declared return type affects what the container
 * can find. The headline: a bean is indexed by the type the factory method declares, and
 * the concrete runtime type only becomes part of the picture once the bean is created.
 */
class InterfaceVsImplementationTest {

    @Test
    void interfaceReturnType_isFoundByTheInterface() {
        new ApplicationContextRunner()
                .withUserConfiguration(InterfaceReturnType.class)
                .run(context -> {
                    assertThat(context.getBeanNamesForType(Foo.class)).containsExactly("foo");
                    assertThat(context.getBean(Foo.class).message()).isEqualTo("from-interface");
                });
    }

    @Test
    void interfaceReturnType_concreteLookupSucceedsOnceTheSingletonExists() {
        new ApplicationContextRunner()
                .withUserConfiguration(InterfaceReturnType.class)
                .run(context -> {
                    // The runner refreshes the context, so this eager singleton already
                    // exists and the container knows its real type.
                    assertThat(context.getBean(DefaultFoo.class).message()).isEqualTo("from-interface");
                });
    }

    @Test
    void interfaceReturnType_concreteLookupIsBlindUntilInstantiation() {
        new ApplicationContextRunner()
                .withUserConfiguration(LazyInterfaceReturnType.class)
                .run(context -> {
                    // Bean is lazy, so nothing has been created yet. A lookup that forbids
                    // eager initialisation sees only the declared type (Foo), not DefaultFoo.
                    assertThat(context.getBeanNamesForType(DefaultFoo.class, true, false)).isEmpty();
                    assertThatExceptionOfType(NoSuchBeanDefinitionException.class)
                            .isThrownBy(() -> context.getBean(DefaultFoo.class));

                    // Force creation, and the very same lookup now reports the concrete type.
                    context.getBean(Foo.class);
                    assertThat(context.getBeanNamesForType(DefaultFoo.class, true, false))
                            .containsExactly("foo");
                });
    }

    @Test
    void concreteReturnType_isFoundByBothTypesEvenBeforeInstantiation() {
        new ApplicationContextRunner()
                .withUserConfiguration(ConcreteReturnType.class)
                .run(context -> {
                    assertThat(context.getBeanNamesForType(Foo.class, true, false)).containsExactly("foo");
                    assertThat(context.getBeanNamesForType(DefaultFoo.class, true, false)).containsExactly("foo");
                    assertThat(context.getBean(Foo.class)).isSameAs(context.getBean(DefaultFoo.class));
                });
    }

    @Test
    void consumerInjectingTheConcreteType_stillResolves() {
        new ApplicationContextRunner()
                .withUserConfiguration(ConcreteConsumer.class)
                .run(context -> {
                    // The provider is declared as Foo, the consumer asks for DefaultFoo.
                    // Autowiring is allowed to initialise candidates to learn their real
                    // type, so the context starts and the consumer is satisfied.
                    assertThat(context).hasNotFailed();
                    assertThat(context.getBean("greeting")).isEqualTo("from-interface");
                });
    }

    @Configuration
    static class InterfaceReturnType {
        @Bean
        Foo foo() {
            return new DefaultFoo("from-interface");
        }
    }

    @Configuration
    static class LazyInterfaceReturnType {
        @Bean
        @Lazy
        Foo foo() {
            return new DefaultFoo("lazy");
        }
    }

    @Configuration
    static class ConcreteReturnType {
        @Bean
        DefaultFoo foo() {
            return new DefaultFoo("from-impl");
        }
    }

    @Configuration
    static class ConcreteConsumer {
        @Bean
        Foo foo() {
            return new DefaultFoo("from-interface");
        }

        @Bean
        String greeting(DefaultFoo foo) {
            return foo.message();
        }
    }
}
