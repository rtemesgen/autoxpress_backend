package com.autoxpress.clinic;

import com.autoxpress.clinic.ClinicModels.ClinicJob;
import com.autoxpress.clinic.ClinicModels.CompleteJobRequest;
import com.autoxpress.clinic.ClinicModels.JobStatus;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClinicService {
    private final ClinicRepository clinic;
    public ClinicService(ClinicRepository clinic) { this.clinic = clinic; }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void complete(int id, CompleteJobRequest request) {
        ClinicJob job = clinic.lock(id);
        if (job.status() != JobStatus.OPEN) throw new IllegalArgumentException("Job is already completed.");
        if (request.completedDate().isBefore(job.openedDate()))
            throw new IllegalArgumentException("Completion cannot predate opening.");
        clinic.complete(id, request);
    }
}
