# LMS

JSP, Servlet, JDBC và PostgreSQL
## Enviroment

1. JDK 17 , Tomcat 10.1xx
2. Maven
3. IDE IntelJJ , Netbean
4. Config Database in DbConfig.java
5. Config DB_PASSWORD and DB_USERNAME in DBConfig.java to connect Database
6. For an existing database, apply `email_verification_migration.sql` before enabling registration email verification. It replaces `token_hash` with the six-digit `otp_token`; previously issued hashed OTPs are invalidated. Fresh databases created from `learningmanagement.sql` already use `otp_token`.
7. Email verification requires `SMTP_HOST` and `MAIL_FROM` in the Tomcat process environment or JVM system properties. `SMTP_PORT` defaults to `587`; if the SMTP server requires authentication, set `SMTP_USERNAME` and `SMTP_PASSWORD` together. Restart Tomcat after changing these settings; do not commit SMTP credentials.

## Package

- `controller`: các servlet
- `dto`: các class dữ liệu
- `dao`: phần làm việc với database
- `util`: kết nối database
- `src/main/webapp/WEB-INF/views`: các trang JSP
