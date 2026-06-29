package com.makumar.iep.ioc;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * Registers the {@link Foo} beans the running application uses.
 *
 * <p>Both factory methods declare the <em>interface</em> ({@code Foo}) as their return
 * type. That single choice drives the behaviour explored in
 * {@link InterfaceVsImplementationTest}: the container indexes a {@code @Bean} method by
 * its declared return type, so before instantiation these beans are only known as
 * {@code Foo}, never as {@code DefaultFoo}.
 *
 * <p>There are two beans of the same type on purpose. Without a second candidate,
 * {@link Primary @Primary} would be meaningless. With it, an unqualified {@code Foo}
 * injection (see {@link FooReporter}) is still unambiguous because {@link #foo()} is the
 * primary. Selecting the non-primary candidate by bean name only works when no primary
 * exists &mdash; that precedence rule is pinned down in {@code QualifierFreeInjectionTest}.
 */
@Configuration
public class FooConfiguration {

    @Bean
    @Primary
    public Foo foo() {
        return new DefaultFoo("primary");
    }

    @Bean
    public Foo reportingFoo() {
        return new DefaultFoo("reporting");
    }
}
