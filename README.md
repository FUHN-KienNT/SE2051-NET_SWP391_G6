# LMS

JSP, Servlet, JDBC và PostgreSQL

## Database setup

The complete fresh database is consolidated into one PostgreSQL `psql` script. From the repository root, run:

```powershell
psql -X -U postgres -d postgres -f .\database\lms_complete.sql
```

The script creates `lms_complete` if it does not exist, then loads the schema, feature migrations, and development seed data. It refuses to replace existing tables or data. The existing `lms` database is left untouched. This file uses `psql` commands (`\gexec` and `\connect`), so run it with `psql` rather than a GUI SQL editor.

The Java default URL now points to `lms_complete`. Set `DB_USERNAME` and `DB_PASSWORD` in the Tomcat process environment or JVM system properties; override `DB_URL` there when using another database. The Java application does not load `.env` automatically.

`database/lms_complete.sql` is the only fresh-install entry point. The individual root SQL files remain available for manual upgrades; `admin_setting_user_migration.sql` is only for the old schema with separate `role` and `category` tables. The consolidated file includes development demo courses and lessons, so use a separate production seed plan for real data.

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

## SePay payment (local development)

1. New databases created by the setup script already include checkout and SePay tables. For an existing LMS database, apply `checkout_registration_migration.sql`, then `sepay_payment_migration.sql`.
2. Configure the following in the Tomcat process environment or JVM system properties. The application does not load `.env` automatically:
   - `SEPAY_ENV`: `sandbox` or `production`.
   - `SEPAY_MERCHANT_ID` and `SEPAY_MERCHANT_SECRET_KEY`: the matching SePay merchant credentials for that environment. Never commit the secret.
   - `SEPAY_IPN_SECRET_KEY`: a separate secret that you create under SePay Payment Gateway → Configuration → IPN.
   - `SEPAY_PUBLIC_BASE_URL`: public HTTPS base URL including the context path, for example `https://your-ngrok-host.ngrok-free.app/lms`.
3. For local callback delivery, run the app on port `8080`, start `ngrok http 8080`, open the LMS through the returned HTTPS URL, and use that same URL in `SEPAY_PUBLIC_BASE_URL`. SePay IPN URL is `${SEPAY_PUBLIC_BASE_URL}/payment/sepay/ipn`.
4. In SePay Payment Gateway → Configuration → IPN, select secret-key authentication and enter the same value as `SEPAY_IPN_SECRET_KEY`. The IPN servlet responds with HTTP 200 for accepted/duplicate notifications and only activates a registration after a verified `ORDER_PAID` notification.
5. The SePay merchant secret signs checkout fields on the server; it is never rendered to the browser. Browser success/error/cancel returns only display the database status and never mark a payment as paid.

Production credentials can move real money even while the LMS runs locally through ngrok. Use `sandbox` credentials for a safe end-to-end local checkout; use `production` only when you intend to perform real transactions.

## Package

- `controller`: các servlet
- `dto`: các class dữ liệu
- `dao`: phần làm việc với database
- `util`: kết nối database
- `src/main/webapp/WEB-INF/views`: các trang JSP
