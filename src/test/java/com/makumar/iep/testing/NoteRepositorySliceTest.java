package com.makumar.iep.testing;

import com.makumar.iep.context.Note;
import com.makumar.iep.context.NoteRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * A narrower alternative to the full integration test. {@code @DataJpaTest} loads only the
 * JPA slice, swaps in an embedded H2 database, and rolls back after each test, so the
 * methods stay isolated without any manual cleanup.
 */
@DataJpaTest
class NoteRepositorySliceTest {

    @Autowired
    private NoteRepository notes;

    @Test
    void savesAndCountsWithinTheSlice() {
        Note saved = notes.save(new Note("slice note"));

        assertNotNull(saved.getId());
        assertEquals(1, notes.count());
        assertEquals("slice note", notes.findById(saved.getId()).orElseThrow().getTitle());
    }
}
