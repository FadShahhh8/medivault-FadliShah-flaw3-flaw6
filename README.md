# MediVault – Flaw 3 and Flaw 6 (Member 2)

TTTN3133 Secure Programming – Group Project, **Case Study 7: MediVault Diagnostic Imaging & DICOM Medical Vault**

Role: Member 2 – Web & DB Auditor (Fadli Shah)

This repository contains the vulnerable and the fixed code for two of the six flaws in the case study:

| Flaw | Vulnerability | Endpoint | Topic | Fix |
|---|---|---|---|---|
| 3 | SQL injection in DICOM study search (CWE-89, OWASP A03:2021) | `POST /pacs/studies/search` | C4 | Whitelist validation, prepared statement, doctor id from the session |
| 6 | Verbose database stack traces (CWE-209, OWASP A05:2021) | `/pacs/error/handler` | C7 | Central error handler, generic message and reference id, full detail in the server log only |

The other four flaws are covered in the other members' repositories. See the group HTML page for the links.

## Files

| File | Purpose |
|---|---|
| `StudySearchVulnerable.java` | **Flaw 3, vulnerable.** Builds the SQL query by string concatenation. Uses an in-memory H2 database with three fictitious studies. Demo only. |
| `InputValidator.java` | **Flaw 3, fix.** Whitelist check: `^[A-Za-z0-9._-]{1,64}$`. |
| `StudyDao.java` | **Flaw 3, fix.** `PreparedStatement` with bound parameters. Database errors are wrapped in `ServiceException`. |
| `StudySearchServlet.java` | **Flaw 3, fix.** The secure search endpoint (validation, session identity, DAO call). |
| `ErrorHandlerVulnerable.java` | **Flaw 6, vulnerable.** Prints the exception message and stack trace into the HTTP response. Demo only. |
| `CentralErrorHandler.java` | **Flaw 6, fix.** Returns a generic JSON message with a random reference id and logs the full detail on the server. |
| `ServiceException.java` | Internal exception whose message is never sent to the client. |
| `DemoLoginServlet.java` | Test helper. Creates a session for doctor id 1. **Not part of the fix.** |
| `pom.xml` | Maven build (Jakarta EE 8 API, H2 for the demo). |
| `web.xml` | Servlet mappings and error pages. |

## Requirements

- JDK 11 or newer
- Apache Tomcat 9 (uses `javax.servlet`; Tomcat 10+ would need `jakarta.*` imports)
- Apache Maven (bundled with NetBeans)
- NetBeans (any recent version) or another IDE that can deploy a Maven WAR project
- `curl` (included in Windows 10/11)

## Setup

1. Create a new Maven **Web Application** project named `MediVault` with the package `com.medivault.pacs`, targeting Tomcat 9 and Jakarta EE 8 Web.
2. Replace the project's `pom.xml` with the one in this repository.
3. Copy all `.java` files into `src/main/java/com/medivault/pacs/`.
4. Copy `web.xml` to `src/main/webapp/WEB-INF/`.
5. Set `META-INF/context.xml` to an empty context:
   ```xml
   <?xml version="1.0" encoding="UTF-8"?>
   <Context/>
   ```
6. Clean and Build, then Run on Tomcat 9.

The commands below assume the application is deployed at `http://localhost:8080/MediVault/`. If your context path is different, replace `MediVault` in the URLs.

## Flaw 3: SQL injection

### Before the fix (vulnerable endpoint `/pacs/vulnerable/search`)

```
curl -X POST -d "studyId=CT1001" http://localhost:8080/MediVault/pacs/vulnerable/search
curl -X POST -d "studyId=' OR '1'='1" http://localhost:8080/MediVault/pacs/vulnerable/search
```

Expected: the first request returns 1 row. The second returns all 3 rows, because the executed query becomes `WHERE id = '' OR '1'='1'`.

### After the fix (secure endpoint `/pacs/studies/search`)

```
curl -i -X POST -d "studyId=' OR '1'='1" http://localhost:8080/MediVault/pacs/studies/search
```

Expected: `HTTP/1.1 400` and `{"error":"Invalid request.","reference":"..."}`. The payload is rejected by the validator before any database call.

## Flaw 6: Verbose stack traces

Log in first (this stores a session cookie), then send a valid search. No database is connected to the secure endpoint, so the request triggers an internal error:

```
curl -c cookies.txt http://localhost:8080/MediVault/pacs/demo-login
curl -i -b cookies.txt -X POST -d "studyId=CT1001" http://localhost:8080/MediVault/pacs/studies/search
```

### Before the fix

In `web.xml`, set the error handler servlet class to `com.medivault.pacs.ErrorHandlerVulnerable`, rebuild and run, then send the two commands above.
Expected: `HTTP/1.1 500` with the internal message, class names with line numbers (for example `StudyDao.java:22`) and the Tomcat framework classes in the response body.

### After the fix

In `web.xml`, set the error handler servlet class back to `com.medivault.pacs.CentralErrorHandler`, rebuild and run, then send the two commands again.
Expected: `HTTP/1.1 500` with only `{"error":"An unexpected error occurred.","reference":"<id>"}`. The Tomcat log contains a line with `errorId=<id>` followed by the full stack trace, so detail stays on the server.

## Notes

- `StudySearchVulnerable.java`, `ErrorHandlerVulnerable.java` and `DemoLoginServlet.java` exist only to demonstrate the attacks safely. The data in the H2 database is fictitious.
- The secure search endpoint has no real data source in this demo. In the real PACS it would use the PostgreSQL connection, with credentials supplied from the environment and not from source code.
- Do not deploy the vulnerable classes to a real system.

## References

- OWASP Top 10:2021, A03 Injection and A05 Security Misconfiguration
- OWASP SQL Injection Prevention Cheat Sheet
- OWASP Error Handling Cheat Sheet
- MITRE CWE-89 and CWE-209
