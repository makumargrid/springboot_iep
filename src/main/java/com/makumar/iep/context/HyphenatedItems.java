package com.makumar.iep.context;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Parses a single hyphen-delimited property (for example {@code ledger-cache-scheduler})
 * straight into a {@code String[]} using a Spring Expression Language expression.
 *
 * <p>The expression {@code #{'${app.items}'.split('-')}} works in two passes: the
 * {@code ${...}} placeholder is resolved first, turning into the literal property value,
 * and then SpEL evaluates {@code 'ledger-cache-scheduler'.split('-')}, which returns the
 * array. Spring binds that array directly to the constructor parameter.
 */
@Component
public class HyphenatedItems {

    private final String[] items;

    public HyphenatedItems(@Value("#{'${app.items}'.split('-')}") String[] items) {
        this.items = items;
    }

    public String[] getItems() {
        return items.clone();
    }
}
