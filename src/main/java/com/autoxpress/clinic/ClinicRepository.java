package com.autoxpress.clinic;

import com.autoxpress.clinic.ClinicModels.ClinicJob;
import com.autoxpress.clinic.ClinicModels.CompleteJobRequest;
import com.autoxpress.clinic.ClinicModels.JobStatus;
import com.autoxpress.clinic.ClinicModels.OpenJobRequest;

import com.autoxpress.common.SqlInsert;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Map;

@Repository
public class ClinicRepository {
    private final JdbcTemplate jdbc;
    private final SqlInsert insert;
    public ClinicRepository(JdbcTemplate jdbc, SqlInsert insert) { this.jdbc = jdbc; this.insert = insert; }

    public int open(OpenJobRequest r) {
        return insert.insert("""
                INSERT INTO clinic_job (customer_id, vehicle_registration, complaint, opened_date)
                VALUES (?, ?, ?, ?)
                """, r.customerId(), r.vehicleRegistration().trim(), r.complaint().trim(), r.openedDate());
    }
    public List<Map<String, Object>> list() { return jdbc.queryForList("SELECT * FROM clinic_job ORDER BY job_id"); }

    public ClinicJob lock(int id) {
        return jdbc.queryForObject("SELECT * FROM clinic_job WHERE job_id=? FOR UPDATE", (rs, row) -> {
            var completed = rs.getDate("completed_date");
            return new ClinicJob(rs.getInt("job_id"), rs.getInt("customer_id"),
                    JobStatus.valueOf(rs.getString("status")), rs.getDate("opened_date").toLocalDate(),
                    completed == null ? null : completed.toLocalDate());
        }, id);
    }
    public void complete(int id, CompleteJobRequest r) {
        jdbc.update("UPDATE clinic_job SET work_done=?, completed_date=?, status='COMPLETED' WHERE job_id=?",
                r.workDone().trim(), r.completedDate(), id);
    }
    public boolean billed(int id) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM sale_item WHERE job_id=?", Integer.class, id) > 0;
    }
}
