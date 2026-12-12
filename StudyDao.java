package com.medivault.pacs;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;

public class StudyDao {
    private final DataSource ds;

    public StudyDao(DataSource ds) {
        this.ds = ds;
    }

    /** FLAW 3 FIX: prepared statement; input is bound as data, never parsed as SQL. */
    public List<String[]> findStudies(String studyId, long doctorId) {
        if (ds == null) {
            // No database configured yet: fail safely, details stay in the server log
            throw new ServiceException("No data source configured", null);
        }
        final String sql =
            "SELECT study_uid, modality, study_date FROM studies "
            + "WHERE study_id = ? AND assigned_doctor_id = ?";
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, studyId);
            ps.setLong(2, doctorId);
            try (ResultSet rs = ps.executeQuery()) {
                List<String[]> rows = new ArrayList<>();
                while (rs.next()) {
                    rows.add(new String[] { rs.getString(1), rs.getString(2), rs.getString(3) });
                }
                return rows;
            }
        } catch (SQLException e) {
            throw new ServiceException("Study query failed", e);
        }
    }
}