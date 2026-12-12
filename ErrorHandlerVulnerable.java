package com.medivault.pacs;

import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** DEMO ONLY (Flaw 6 vulnerable version): leaks the stack trace to the client. */
public class ErrorHandlerVulnerable extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        handle(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        handle(req, resp);
    }

    private void handle(HttpServletRequest req, HttpServletResponse resp) throws IOException {
    Throwable t = (Throwable) req.getAttribute("javax.servlet.error.exception");
    resp.setStatus(500);
    resp.setContentType("text/plain;charset=UTF-8");
    PrintWriter out = resp.getWriter();
    out.println("status=" + req.getAttribute("javax.servlet.error.status_code"));
    out.println("message=" + req.getAttribute("javax.servlet.error.message"));
    out.println("servlet=" + req.getAttribute("javax.servlet.error.servlet_name"));
    if (t != null) {
        out.println("Error: " + t.getMessage());
        t.printStackTrace(out);
    } else {
        out.println("No exception object was passed to the handler");
    }
}
}