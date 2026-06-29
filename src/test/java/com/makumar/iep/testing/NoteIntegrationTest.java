package com.makumar.iep.testing;

import com.makumar.iep.context.Note;
import com.makumar.iep.context.NoteRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A plain integration-test template: boot the whole application against the auto-configured
 * in-memory H2 database and make structural assertions with the standard JUnit 5 API.
 *
 * <p>Use this shape when you want confidence that the wiring holds together end to end -
 * the context starts, the beans you expect are present, and the persistence layer actually
 * round-trips data.
 */
@SpringBootTest
class NoteIntegrationTest {

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private NoteRepository notes;

    @Test
    void contextStartsAndExposesTheExpectedBeans() {
        assertNotNull(applicationContext);
        assertNotNull(applicationContext.getBean(NoteRepository.class));
    }

    @Test
    void repositoryRoundTripsANote() {
        Note saved = notes.save(new Note("integration note"));

        assertNotNull(saved.getId(), "an id should be assigned on save");

        Note found = notes.findById(saved.getId()).orElseThrow();
        assertEquals("integration note", found.getTitle());
        assertTrue(notes.existsById(saved.getId()));
    }
}
