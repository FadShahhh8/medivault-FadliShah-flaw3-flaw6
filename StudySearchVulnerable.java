package com.medivault.pacs;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * DEMO ONLY (Flaw 3, vulnerable version). Uses an in-memory H2 database with
 * fictitious data so the SQL injection can be demonstrated safely.
 * Not part of the fix.
 */
@WebServlet("/pacs/vulnerable/search")
public class StudySearchVulnerable extends HttpServlet {
    private static final String URL = "jdbc:h2:mem:pacs;DB_CLOSE_DELAY=-1";

    @Override
    public void init() throws ServletException {
        try {
            Class.forName("org.h2.Driver");
            try (Connection c = DriverManager.getConnection(URL);
                 Statement st = c.createStatement()) {
                st.execute("CREATE TABLE IF NOT EXISTS studies("
                    + "id VARCHAR(20), study_uid VARCHAR(40), patient_name VARCHAR(40), "
                    + "modality VARCHAR(10), assigned_doctor_id INT)");
                ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM studies");
                rs.next();
                if (rs.getInt(1) == 0) {
                    st.execute("INSERT INTO studies VALUES ('CT1001','1.2.840.1001','Patient A','CT',1)");
                    st.execute("INSERT INTO studies VALUES ('CT1002','1.2.840.1002','Patient B','CT',2)");
                    st.execute("INSERT INTO studies VALUES ('MR2001','1.2.840.2001','Patient C','MR',3)");
                }
            }
        } catch (ClassNotFoundException | SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String id = req.getParameter("studyId");
        resp.setContentType("text/plain;charset=UTF-8");
        PrintWriter out = resp.getWriter();
        // VULNERABLE: user input is concatenated into the SQL string
        String sql = "SELECT study_uid, patient_name, modality FROM studies WHERE id = '" + id + "'";
        out.println("Query run: " + sql);
        try (Connection c = DriverManager.getConnection(URL);
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            int n = 0;
            while (rs.next()) {
                out.println(rs.getString(1) + " | " + rs.getString(2) + " | " + rs.getString(3));
                n++;
            }
            out.println(n + " row(s) returned");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}