package com.lms.service;

import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeRequestUrl;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeTokenRequest;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.googleapis.auth.oauth2.GoogleTokenResponse;
import com.google.api.client.http.HttpTransport;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.List;
import java.util.Set;

/** Server-side Google OpenID Connect authorization-code flow. */
public class GoogleOAuthClient {

    private static final String AUTHORIZATION_ENDPOINT = "https://accounts.google.com/o/oauth2/v2/auth";
    private static final Set<String> VALID_ISSUERS = Set.of(
            "https://accounts.google.com", "accounts.google.com");
    private static final HttpTransport HTTP_TRANSPORT = new NetHttpTransport();
    private static final JsonFactory JSON_FACTORY = GsonFactory.getDefaultInstance();

    private final String clientId = setting("GOOGLE_CLIENT_ID", "");
    private final String clientSecret = setting("GOOGLE_CLIENT_SECRET", "");
    private final String redirectUri = setting("GOOGLE_REDIRECT_URI",
            "http://localhost:8080/lms/auth/google/callback");

    public boolean isConfigured() {
        return !clientId.isBlank() && !clientSecret.isBlank() && !redirectUri.isBlank();
    }

    public String authorizationUrl(String state, String nonce) {
        GoogleAuthorizationCodeRequestUrl authorizationUrl = new GoogleAuthorizationCodeRequestUrl(
                clientId, AUTHORIZATION_ENDPOINT, List.of("openid", "email", "profile"));
        authorizationUrl.setRedirectUri(redirectUri);
        authorizationUrl.setState(state);
        authorizationUrl.set("nonce", nonce);
        authorizationUrl.set("prompt", "select_account");
        return authorizationUrl.build();
    }

    public GoogleIdentity exchangeAndVerify(String code, String expectedNonce)
            throws IOException, GeneralSecurityException {
        GoogleTokenResponse tokenResponse = new GoogleAuthorizationCodeTokenRequest(
                HTTP_TRANSPORT, JSON_FACTORY, clientId, clientSecret, code, redirectUri)
                .execute();
        GoogleIdToken idToken = tokenResponse.parseIdToken();
        if (idToken == null) {
            throw new GeneralSecurityException("Google did not return an ID token.");
        }

        GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(HTTP_TRANSPORT, JSON_FACTORY)
                .setAudience(List.of(clientId))
                .build();
        if (!verifier.verify(idToken)) {
            throw new GeneralSecurityException("Google ID token validation failed.");
        }

        GoogleIdToken.Payload payload = idToken.getPayload();
        String issuer = payload.getIssuer();
        if (!VALID_ISSUERS.contains(issuer)) {
            throw new GeneralSecurityException("Unexpected Google ID token issuer.");
        }
        Object nonceClaim = payload.get("nonce");
        if (expectedNonce == null || !expectedNonce.equals(nonceClaim)) {
            throw new GeneralSecurityException("Google ID token nonce validation failed.");
        }

        String subject = payload.getSubject();
        String email = payload.getEmail();
        boolean emailVerified = Boolean.TRUE.equals(payload.getEmailVerified());
        Object nameClaim = payload.get("name");
        String fullName = nameClaim == null ? "" : nameClaim.toString();
        if (subject == null || subject.isBlank() || email == null || email.isBlank() || !emailVerified) {
            throw new GeneralSecurityException("Google account did not provide a verified email identity.");
        }
        return new GoogleIdentity(subject, email, fullName, true);
    }

    private static String setting(String key, String defaultValue) {
        String value = System.getenv(key);
        if (value == null || value.isBlank()) {
            value = System.getProperty(key);
        }
        return value == null || value.isBlank() ? defaultValue : value.trim();
    }
}
