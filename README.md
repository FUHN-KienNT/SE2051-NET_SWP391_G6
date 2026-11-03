# LMS

JSP, Servlet, JDBC và PostgreSQL
##!!! Running all script migration before running project .
## Enviroment

1. JDK 17 , Tomcat 10.1xx
2. Maven
3. IDE IntelJJ , Netbean
4. Config Database in DbConfig.java
5. Config DB_PASSWORD and DB_USERNAME in DBConfig.java to connect Database
6. For an existing database, apply `email_verification_migration.sql` before enabling registration email verification. It replaces `token_hash` with the six-digit `otp_token`; previously issued hashed OTPs are invalidated. Fresh databases created from `learningmanagement.sql` already use `otp_token`.
7. Email verification requires `SMTP_HOST` and `MAIL_FROM` in the Tomcat process environment or JVM system properties. `SMTP_PORT` defaults to `587`; if the SMTP server requires authentication, set `SMTP_USERNAME` and `SMTP_PASSWORD` together. Restart Tomcat after changing these settings; do not commit SMTP credentials.
8. For password reset, apply `password_reset_migration.sql` to an existing database. Password reset sends a six-digit code to active or inactive accounts, expires the code after 10 minutes, and allows at most five incorrect attempts. Password reset email uses the SMTP settings above.

## Google sign-in

1. Apply `google_login_migration.sql` to an existing LMS database. Fresh databases created from `learningmanagement.sql` already include the Google identity columns.
2. In Google Cloud Console, create an OAuth client of type **Web application** and register this local redirect URI exactly: `http://localhost:8080/lms/auth/google/callback`.
3. Set `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET`, and `GOOGLE_REDIRECT_URI` in the Tomcat process environment or JVM system properties. For local use, `GOOGLE_REDIRECT_URI` should be `http://localhost:8080/lms/auth/google/callback`; use the public HTTPS callback in a deployed environment. The application does not load `.env` files automatically. Keep the client secret out of source control.
4. Configure SMTP as described above. A first-time Google account is created as an active student without the email OTP and receives one randomly generated 8-character temporary password by email. Google identity is matched by its stable `sub`; the temporary password is stored as a PBKDF2 hash. Existing local passwords are upgraded to PBKDF2 after a successful password login.
5. Users can change their password at `/change-password` after signing in, or request a one-time reset code from the login page. If SMTP delivery fails, Google sign-in still works and the account retries sending the temporary password on a later Google sign-in.

## Package

- `controller`: các servlet
- `dto`: các class dữ liệu
- `dao`: phần làm việc với database
- `util`: kết nối database
- `src/main/webapp/WEB-INF/views`: các trang JSP
