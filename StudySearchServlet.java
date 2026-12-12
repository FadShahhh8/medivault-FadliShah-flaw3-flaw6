package com.medivault.pacs;

import java.io.IOException;
import java.util.List;
import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.sql.DataSource;

public class StudySearchServlet extends HttpServlet {
    private DataSource ds;

    @Override
    public void init() {
        try {
            Context ctx = new InitialContext();
            ds = (DataSource) ctx.lookup("java:comp/env/jdbc/MediVaultDB");
        } catch (NamingException e) {
            ds = null; // no database configured: StudyDao fails safely with a generic 500
            log("DataSource jdbc/MediVaultDB not configured");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // 1. Whitelist validation
        String studyId = InputValidator.requireStudyId(req.getParameter("studyId"));

        // 2. Identity comes from the session, never from the request
        HttpSession session = req.getSession(false);
        Object attr = (session == null) ? null : session.getAttribute("doctorId");
        if (!(attr instanceof Long)) {
            resp.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        long doctorId = (Long) attr;

        // 3. Parameterised query
        List<String[]> rows = new StudyDao(ds).findStudies(studyId, doctorId);

        resp.setContentType("application/json;charset=UTF-8");
        resp.setHeader("Cache-Control", "no-store");
        resp.setHeader("X-Content-Type-Options", "nosniff");
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < rows.size(); i++) {
            String[] r = rows.get(i);
            if (i > 0) {
                json.append(',');
            }
            json.append("{\"studyUid\":\"").append(esc(r[0]))
                .append("\",\"modality\":\"").append(esc(r[1]))
                .append("\",\"date\":\"").append(esc(r[2])).append("\"}");
        }
        resp.getWriter().write(json.append(']').toString());
    }

    private static String esc(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"").replaceAll("\\p{Cntrl}", "");
    }
}