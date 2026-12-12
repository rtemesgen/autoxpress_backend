package com.autoxpress.reports;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Repository
public class ReportRepository {
    private final JdbcTemplate jdbc;
    public ReportRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public List<Map<String, Object>> debtors() {
        return jdbc.queryForList("""
                SELECT b.sale_id, c.name, b.total, b.paid, b.balance, b.due_date
                FROM sale_balance b JOIN customer c ON c.customer_id=b.customer_id
                WHERE b.balance>0 ORDER BY b.due_date
                """);
    }
    public List<Map<String, Object>> sales(LocalDate from, LocalDate to) {
        dates(from, to);
        return jdbc.queryForList("""
                SELECT sale_date, SUM(total) AS invoiced_revenue FROM sale_balance
                WHERE sale_date BETWEEN ? AND ? GROUP BY sale_date ORDER BY sale_date
                """, from, to);
    }
    public List<Map<String, Object>> collections(LocalDate from, LocalDate to) {
        dates(from, to);
        return jdbc.queryForList("""
                SELECT paid_date, SUM(amount) AS collections FROM payment
                WHERE paid_date BETWEEN ? AND ? GROUP BY paid_date ORDER BY paid_date
                """, from, to);
    }
    public List<Map<String, Object>> clinic() {
        return jdbc.queryForList("""
                SELECT j.job_id, c.name, j.vehicle_registration, j.status, j.work_done,
                       i.sale_id, i.unit_price AS service_charge
                FROM clinic_job j JOIN customer c ON c.customer_id=j.customer_id
                LEFT JOIN sale_item i ON i.job_id=j.job_id ORDER BY j.job_id
                """);
    }
    private void dates(LocalDate from, LocalDate to) {
        if (from.isAfter(to)) throw new IllegalArgumentException("Start date must not follow end date.");
    }
}
