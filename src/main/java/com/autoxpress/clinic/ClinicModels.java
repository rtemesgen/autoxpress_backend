package com.autoxpress.clinic;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

/** Related data types kept together for this feature. */
public final class ClinicModels {
    private ClinicModels() {}

    public enum JobStatus { OPEN, COMPLETED }

    public record OpenJobRequest(
            @Positive int customerId,
            @NotBlank @Size(max = 30) String vehicleRegistration,
            @NotBlank @Size(max = 255) String complaint,
            @NotNull LocalDate openedDate) {}

    public record CompleteJobRequest(
            @NotBlank @Size(max = 255) String workDone,
            @NotNull LocalDate completedDate) {}

    public record ClinicJob(int id, int customerId, JobStatus status, LocalDate openedDate, LocalDate completedDate) {}
}
