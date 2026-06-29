package com.makumar.iep.ioc;

/**
 * Plain implementation of {@link Foo}. Carries a label so that two beans built from
 * the same class can still be told apart in the disambiguation examples.
 */
public class DefaultFoo implements Foo {

    private final String label;

    public DefaultFoo(String label) {
        this.label = label;
    }

    @Override
    public String message() {
        return label;
    }
}
