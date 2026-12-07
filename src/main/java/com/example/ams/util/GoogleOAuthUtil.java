package com.example.ams.util;

import com.example.ams.dto.GoogleAccountDTO;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.math.BigInteger;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.MessageDigest;
import java.security.Signature;
import java.security.spec.RSAPublicKeySpec;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;

/** Giao tiep Google OAuth bang authorization code; khong tin email do trinh duyet tu gui */
public class GoogleOAuthUtil {

    private static final String AUTHORIZE_URL = "https://accounts.google.com/o/oauth2/v2/auth";
    private static final String TOKEN_URL = "https://oauth2.googleapis.com/token";
    private static final String KEYS_URL = "https://www.googleapis.com/oauth2/v3/certs";
    private static final ObjectMapper JSON = new ObjectMapper();
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private final String clientId;
    private final String clientSecret;
    private final String redirectUri;

    public GoogleOAuthUtil() {
        this(
            AppConfig.get("google.client.id"),
            AppConfig.get("google.client.secret"),
            AppConfig.get("google.redirect.uri")
        );
    }

    public GoogleOAuthUtil(String clientId, String clientSecret, String redirectUri) {
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.redirectUri = redirectUri;
    }

    /**
     * Kiem tra cau hinh truoc khi bat dau dang nhap
     * Cac phan xu ly trong ham
     * - Yeu cau du Client ID, Client Secret va callback URL
     * - Callback dung HTTPS; cho HTTP o localhost de phat trien
     */
    // author: HuyLQ
    public boolean isConfigured() {
        if (
            clientId == null ||
            clientId.isBlank() ||
            clientSecret == null ||
            clientSecret.isBlank() ||
            redirectUri == null ||
            redirectUri.isBlank()
        ) {
            return false;
        }
        try {
            URI uri = URI.create(redirectUri);
            boolean local = "localhost".equals(uri.getHost()) || "127.0.0.1".equals(uri.getHost());
            if (!"https".equals(uri.getScheme()) && !(local && "http".equals(uri.getScheme()))) {
                return false;
            }
            return (
                uri.getHost() != null &&
                uri.getUserInfo() == null &&
                uri.getFragment() == null &&
                uri.getQuery() == null &&
                uri.getPath().endsWith("/auth/google/callback")
            );
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Tao duong dan sang Google
     * Cac phan xu ly trong ham
     * - Kiem tra cau hinh va bam verifier thanh PKCE challenge
     * - Gui state, nonce, scope va callback URL bang query da encode
     */
    // author: HuyLQ
    public String getAuthUrl(String state, String nonce, String verifier) throws Exception {
        if (!isConfigured()) {
            throw new IllegalStateException("Google Sign-In is not configured. Please contact the administrator.");
        }
        byte[] digest = MessageDigest.getInstance("SHA-256").digest(verifier.getBytes(StandardCharsets.US_ASCII));
        String challenge = Base64.getUrlEncoder().withoutPadding().encodeToString(digest);
        return (
            AUTHORIZE_URL +
            "?response_type=code&scope=" +
            encode("openid email profile") +
            "&client_id=" +
            encode(clientId) +
            "&redirect_uri=" +
            encode(redirectUri) +
            "&state=" +
            encode(state) +
            "&nonce=" +
            encode(nonce) +
            "&code_challenge=" +
            encode(challenge) +
            "&code_challenge_method=S256&prompt=select_account"
        );
    }

    /**
     * Doi ma Google thanh danh tinh da xac thuc
     * Cac phan xu ly trong ham
     * - Doi code lay ID token bang HTTP phia server, kem PKCE verifier
     * - Kiem tra chu ky va claim truoc khi tao GoogleAccountDTO
     */
    // author: HuyLQ
    public GoogleAccountDTO authenticate(String code, String verifier, String nonce) throws Exception {
        if (
            !isConfigured() ||
            code == null ||
            code.isBlank() ||
            code.length() > 4096 ||
            verifier == null ||
            nonce == null
        ) {
            throw new IllegalArgumentException("Google sign-in response is invalid. Please try again.");
        }
        return verifyIdToken(exchangeCode(code, verifier).path("id_token").asText(), nonce);
    }

    /** Doi code bang POST phia server; secret va verifier khong xuat hien trong URL/log */
    // author: HuyLQ
    protected JsonNode exchangeCode(String code, String verifier) throws Exception {
        String body =
            "grant_type=authorization_code&code=" +
            encode(code) +
            "&client_id=" +
            encode(clientId) +
            "&client_secret=" +
            encode(clientSecret) +
            "&redirect_uri=" +
            encode(redirectUri) +
            "&code_verifier=" +
            encode(verifier);
        HttpRequest request = HttpRequest.newBuilder(URI.create(TOKEN_URL))
            .timeout(Duration.ofSeconds(15))
            .header("Content-Type", "application/x-www-form-urlencoded")
            .POST(HttpRequest.BodyPublishers.ofString(body))
            .build();
        return readJson(request);
    }

    /** Lay khoa tu dia chi Google co dinh; khong dung dia chi khoa do token cung cap */
    // author: HuyLQ
    protected JsonNode loadKeys() throws Exception {
        return readJson(HttpRequest.newBuilder(URI.create(KEYS_URL)).timeout(Duration.ofSeconds(15)).GET().build());
    }

    /** Kiem tra HTTP status va kich thuoc JSON; khong dua token vao thong bao loi */
    // author: HuyLQ
    private JsonNode readJson(HttpRequest request) throws Exception {
        HttpResponse<String> response = client.send(
            request,
            HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)
        );
        if (response.statusCode() != 200 || response.body().length() > 100_000) {
            throw new IOException("Google authentication service did not return a valid response.");
        }
        return JSON.readTree(response.body());
    }

    /**
     * Xac minh ID token truoc khi dung email
     * Cac phan xu ly trong ham
     * - Chi nhan RS256; xac minh chu ky bang khoa Google theo kid
     * - Kiem tra issuer, audience, azp, thoi han va nonce cua luot dang nhap
     * - Yeu cau sub/email hop le, email_verified=true; khong nhan role tu Google
     */
    GoogleAccountDTO verifyIdToken(String token, String expectedNonce) throws Exception {
        if (token == null || token.length() > 32_000 || expectedNonce == null) {
            throw invalidToken("missing_token_or_nonce");
        }
        String[] parts = token.split("\\.", -1);
        if (parts.length != 3) {
            throw invalidToken("invalid_token_format");
        }
        Base64.Decoder decoder = Base64.getUrlDecoder();
        JsonNode header = JSON.readTree(decoder.decode(parts[0]));
        if (!"RS256".equals(header.path("alg").asText()) || header.path("kid").asText().isBlank()) {
            throw invalidToken("unsupported_signature_header");
        }
        boolean signatureValid = false;
        for (JsonNode key : loadKeys().path("keys")) {
            if (
                !header.path("kid").asText().equals(key.path("kid").asText()) || !"RSA".equals(key.path("kty").asText())
            ) {
                continue;
            }
            BigInteger modulus = new BigInteger(1, decoder.decode(key.path("n").asText()));
            BigInteger exponent = new BigInteger(1, decoder.decode(key.path("e").asText()));
            Signature signature = Signature.getInstance("SHA256withRSA");
            signature.initVerify(KeyFactory.getInstance("RSA").generatePublic(new RSAPublicKeySpec(modulus, exponent)));
            signature.update((parts[0] + "." + parts[1]).getBytes(StandardCharsets.US_ASCII));
            signatureValid = signature.verify(decoder.decode(parts[2]));
            break;
        }
        if (!signatureValid) {
            throw invalidToken("signature_or_key_mismatch");
        }
        JsonNode claims = JSON.readTree(decoder.decode(parts[1]));
        String issuer = claims.path("iss").asText();
        if (!"https://accounts.google.com".equals(issuer) && !"accounts.google.com".equals(issuer)) {
            throw invalidToken("issuer_mismatch");
        }
        JsonNode audiences = claims.path("aud");
        boolean audienceMatches = clientId.equals(audiences.asText());
        if (audiences.isArray()) {
            audienceMatches = false;
            for (JsonNode audience : audiences) {
                if (clientId.equals(audience.asText())) {
                    audienceMatches = true;
                }
            }
            if (audiences.size() > 1 && !clientId.equals(claims.path("azp").asText())) {
                throw invalidToken("authorized_party_mismatch");
            }
        }
        if (!audienceMatches || (claims.has("azp") && !clientId.equals(claims.path("azp").asText()))) {
            throw invalidToken("audience_mismatch");
        }
        long now = Instant.now().getEpochSecond();
        if (!claims.path("exp").isIntegralNumber()) {
            throw invalidToken("token_expiry_missing_or_invalid");
        }
        if (claims.path("exp").asLong() <= now) {
            long expiredSeconds = now - claims.path("exp").asLong();
            throw invalidToken("token_expired_seconds=" + expiredSeconds);
        }
        if (!claims.path("iat").isIntegralNumber()) {
            throw invalidToken("token_issued_time_missing_or_invalid");
        }
        if (claims.path("iat").asLong() > now + 60) {
            long aheadSeconds = claims.path("iat").asLong() - now;
            throw invalidToken("token_issued_in_future_seconds=" + aheadSeconds);
        }
        if (claims.has("nbf")) {
            if (!claims.path("nbf").isIntegralNumber()) {
                throw invalidToken("token_not_before_invalid");
            }
            if (claims.path("nbf").asLong() > now + 60) {
                long aheadSeconds = claims.path("nbf").asLong() - now;
                throw invalidToken("token_not_valid_yet_seconds=" + aheadSeconds);
            }
        }
        if (!expectedNonce.equals(claims.path("nonce").asText())) {
            throw invalidToken("nonce_mismatch");
        }
        String subject = claims.path("sub").asText();
        String email = claims.path("email").asText();
        if (
            subject.isBlank() ||
            subject.length() > 255 ||
            email.length() > 100 ||
            !email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+") ||
            !claims.path("email_verified").isBoolean() ||
            !claims.path("email_verified").asBoolean()
        ) {
            throw invalidToken("identity_or_email_invalid");
        }
        return new GoogleAccountDTO(subject, email, claims.path("name").asText(), true, claims.path("hd").asText());
    }

    // Chi luu ma ly do do code dinh nghia; khong chua token, email hoac Client Secret
    public static class IdentityValidationException extends IllegalArgumentException {

        private final String reason;

        private IdentityValidationException(String reason) {
            super("Google identity could not be verified. Please sign in again.");
            this.reason = reason;
        }

        // author: HuyLQ
        public String getReason() {
            return reason;
        }
    }

    // author: HuyLQ
    private IllegalArgumentException invalidToken(String reason) {
        return new IdentityValidationException(reason);
    }

    // author: HuyLQ
    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
