package com.makumar.iep.context;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class HyphenatedItemsTest {

    @Autowired
    private HyphenatedItems items;

    @Test
    void splitsThePropertyOnHyphensIntoAnArray() {
        assertThat(items.getItems()).containsExactly("ledger", "cache", "scheduler");
    }
}
