package com.makumar.iep.context;

import java.sql.Connection;
import java.sql.SQLException;

import javax.sql.DataSource;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("local")
class LocalProfileDataSourceTest {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private NoteRepository notes;

    @Test
    void localProfileBacksTheApplicationWithH2() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            assertThat(connection.getMetaData().getDatabaseProductName()).isEqualTo("H2");
        }
    }

    @Test
    void repositoryPersistsAgainstTheEmbeddedDatabase() {
        Note saved = notes.save(new Note("release checklist"));

        assertThat(saved.getId()).isNotNull();
        assertThat(notes.findById(saved.getId()))
                .get()
                .extracting(Note::getTitle)
                .isEqualTo("release checklist");
    }
}
