package com.medivault.pacs;

import java.io.IOException;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * FLAW 6 FIX: one place handles every error.
 * Client gets a generic message and a reference id. Full detail goes to the server log only.
 */
public class CentralErrorHandler extends HttpServlet {
    private static final Logger LOG = Logger.getLogger("medivault.error");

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
        Object codeAttr = req.getAttribute("javax.servlet.error.status_code");
        String errorId = UUID.randomUUID().toString();

        int status;
        if (t instanceof IllegalArgumentException) {
            status = 400;
        } else if (t == null && codeAttr instanceof Integer
                && (Integer) codeAttr >= 400 && (Integer) codeAttr < 600) {
            status = (Integer) codeAttr;
        } else {
            status = 500;
        }

        String publicMsg;
        switch (status) {
            case 400: publicMsg = "Invalid request."; break;
            case 401: publicMsg = "Authentication required."; break;
            case 403: publicMsg = "Access denied."; break;
            case 404: publicMsg = "Resource not found."; break;
            case 405: publicMsg = "Method not allowed."; break;
            default:  publicMsg = "An unexpected error occurred."; break;
        }

        // Strip CR/LF from user-influenced values before logging (prevents log forging)
        String uri = String.valueOf(req.getAttribute("javax.servlet.error.request_uri"))
                .replaceAll("[\\r\\n]", "_");
        LOG.log(Level.SEVERE, "errorId=" + errorId + " status=" + status + " uri=" + uri, t);
        getServletContext().log("errorId=" + errorId + " status=" + status + " uri=" + uri, t);

        resp.setStatus(status);
        resp.setContentType("application/json;charset=UTF-8");
        resp.setHeader("Cache-Control", "no-store");
        resp.setHeader("X-Content-Type-Options", "nosniff");
        resp.getWriter().write("{\"error\":\"" + publicMsg + "\",\"reference\":\"" + errorId + "\"}");
    }
}