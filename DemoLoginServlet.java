package com.medivault.pacs;

import java.io.IOException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/** Demo helper only (not part of the fix): logs in as doctor 1 for testing. */
@WebServlet("/pacs/demo-login")
public class DemoLoginServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession old = req.getSession(false);
        if (old != null) {
            old.invalidate();
        }
        req.getSession(true).setAttribute("doctorId", 1L);
        resp.setContentType("text/plain");
        resp.getWriter().write("Demo login OK");
    }
}