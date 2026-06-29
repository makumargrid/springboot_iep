package com.makumar.iep.context;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class SchedulePropertiesTest {

    @Autowired
    private ScheduleProperties schedule;

    @Test
    void bindsIsoFormatsWithoutHelp() {
        assertThat(schedule.getReleaseDate()).isEqualTo(LocalDate.of(2026, 1, 15));
        assertThat(schedule.getMaintenanceWindow()).isEqualTo(LocalDateTime.of(2026, 1, 15, 9, 30, 0));
    }

    @Test
    void bindsCustomFormatsViaDateTimeFormat() {
        assertThat(schedule.getReviewDate()).isEqualTo(LocalDate.of(2026, 1, 15));
        assertThat(schedule.getCutoff()).isEqualTo(LocalDateTime.of(2026, 1, 15, 9, 30));
    }
}
