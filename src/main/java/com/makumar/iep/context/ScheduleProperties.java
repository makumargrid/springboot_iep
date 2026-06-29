package com.makumar.iep.context;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * Binds a handful of date and time properties into Java 8 types.
 *
 * <p>Spring Boot's binder understands ISO-8601 out of the box, so {@code releaseDate} and
 * {@code maintenanceWindow} need no help. The other two arrive in non-ISO shapes, so
 * {@link DateTimeFormat @DateTimeFormat} tells the binder how to read them. The same
 * annotation that drives MVC parameter binding is honoured here during property binding.
 */
@ConfigurationProperties(prefix = "app.schedule")
public class ScheduleProperties {

    /** ISO date, e.g. {@code 2026-01-15}. */
    private LocalDate releaseDate;

    /** Day-first date, e.g. {@code 15/01/2026}. */
    @DateTimeFormat(pattern = "dd/MM/yyyy")
    private LocalDate reviewDate;

    /** ISO date-time, e.g. {@code 2026-01-15T09:30:00}. */
    private LocalDateTime maintenanceWindow;

    /** Space-separated date-time, e.g. {@code 2026-01-15 09:30}. */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime cutoff;

    public LocalDate getReleaseDate() {
        return releaseDate;
    }

    public void setReleaseDate(LocalDate releaseDate) {
        this.releaseDate = releaseDate;
    }

    public LocalDate getReviewDate() {
        return reviewDate;
    }

    public void setReviewDate(LocalDate reviewDate) {
        this.reviewDate = reviewDate;
    }

    public LocalDateTime getMaintenanceWindow() {
        return maintenanceWindow;
    }

    public void setMaintenanceWindow(LocalDateTime maintenanceWindow) {
        this.maintenanceWindow = maintenanceWindow;
    }

    public LocalDateTime getCutoff() {
        return cutoff;
    }

    public void setCutoff(LocalDateTime cutoff) {
        this.cutoff = cutoff;
    }
}
