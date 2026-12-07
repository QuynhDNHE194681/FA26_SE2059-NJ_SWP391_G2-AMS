package com.example.ams.util;

import static org.junit.Assert.*;

import com.example.ams.dto.GoogleAccountDTO;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.Signature;
import java.security.interfaces.RSAPublicKey;
import java.time.Instant;
import java.util.Base64;
import org.junit.Before;
import org.junit.Test;

// Ký ID token bằng RSA thử nghiệm; tuyệt đối không gọi Google hay dùng secret thật.
public class GoogleOAuthUtilTest {

    private static final ObjectMapper JSON = new ObjectMapper();
    private KeyPair keys;
    private ObjectNode claims;
    private GoogleOAuthUtil oauth;

    @Before
    public void setup() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        keys = generator.generateKeyPair();
        claims = JSON.createObjectNode();
        claims.put("iss", "https://accounts.google.com");
        claims.put("aud", "test-client");
        claims.put("sub", "google-subject-123");
        claims.put("email", "aa@gmail.com");
        claims.put("email_verified", true);
        claims.put("name", "Example Student");
        claims.put("nonce", "expected-nonce");
        claims.put("iat", Instant.now().getEpochSecond());
        claims.put("exp", Instant.now().getEpochSecond() + 300);
        oauth = new GoogleOAuthUtil("test-client", "test-secret", "http://localhost:8080/ams/auth/google/callback") {
            @Override
            protected JsonNode loadKeys() {
                RSAPublicKey publicKey = (RSAPublicKey) keys.getPublic();
                ObjectNode key = JSON.createObjectNode();
                key.put("kid", "test-key");
                key.put("kty", "RSA");
                key.put("n", encode(unsigned(publicKey.getModulus().toByteArray())));
                key.put("e", encode(unsigned(publicKey.getPublicExponent().toByteArray())));
                ObjectNode document = JSON.createObjectNode();
                document.putArray("keys").add(key);
                return document;
            }

            @Override
            protected JsonNode exchangeCode(String code, String verifier) throws Exception {
                assertEquals("authorization-code", code);
                assertEquals("verifier", verifier);
                ObjectNode response = JSON.createObjectNode();
                response.put("id_token", token());
                return response;
            }
        };
    }

    @Test
    public void rejectedTokenHasSafeDiagnosticReason() throws Exception {
        claims.put("nonce", "private-nonce-from-another-login");
        try {
            oauth.verifyIdToken(token(), "expected-nonce");
            fail("Token with another nonce must be rejected");
        } catch (GoogleOAuthUtil.IdentityValidationException e) {
            assertEquals("nonce_mismatch", e.getReason());
            assertFalse(e.getMessage().contains("private-nonce"));
            assertFalse(e.getMessage().contains("aa@gmail.com"));
        }
    }

    @Test
    public void signedTokenProducesVerifiedGoogleIdentity() throws Exception {
        GoogleAccountDTO identity = oauth.authenticate("authorization-code", "verifier", "expected-nonce");
        assertEquals("aa@gmail.com", identity.email());
        assertEquals("google-subject-123", identity.googleId());
        assertTrue(identity.emailVerified());
    }

    @Test
    public void authorizationUrlContainsNoncePkceStateAndExactRedirect() throws Exception {
        String url = oauth.getAuthUrl("state&extra", "nonce", "verifier");
        assertTrue(url.startsWith("https://accounts.google.com/o/oauth2/v2/auth?"));
        assertTrue(url.contains("state=state%26extra"));
        assertTrue(url.contains("nonce=nonce"));
        assertTrue(url.contains("code_challenge_method=S256"));
        assertTrue(url.contains("redirect_uri=http%3A%2F%2Flocalhost%3A8080%2Fams%2Fauth%2Fgoogle%2Fcallback"));
        assertFalse(url.contains("test-secret"));
        assertFalse(url.contains("code_verifier="));
    }

    @Test
    public void rejectsWrongIssuerAudienceAndNonce() throws Exception {
        for (String field : new String[] { "iss", "aud", "nonce" }) {
            JsonNode old = claims.get(field);
            claims.put(field, "wrong");
            rejectToken(token());
            claims.set(field, old);
        }
    }

    @Test
    public void rejectsExpiredFutureAndUnverifiedClaims() throws Exception {
        claims.put("exp", Instant.now().getEpochSecond() - 1);
        rejectToken(token());
        claims.put("exp", Instant.now().getEpochSecond() + 300);
        claims.put("iat", Instant.now().getEpochSecond() + 600);
        rejectToken(token());
        claims.put("iat", Instant.now().getEpochSecond());
        claims.put("email_verified", false);
        rejectToken(token());
        claims.put("email_verified", "true");
        rejectToken(token());
    }

    @Test
    public void rejectsTamperedSignatureAndUnknownKey() throws Exception {
        String token = token();
        int separator = token.lastIndexOf('.');
        byte[] signature = Base64.getUrlDecoder().decode(token.substring(separator + 1));
        signature[0] ^= 1;
        rejectToken(token.substring(0, separator + 1) + encode(signature));
        String header = encode("{\"alg\":\"RS256\",\"kid\":\"unknown\"}".getBytes(StandardCharsets.UTF_8));
        rejectToken(header + token.substring(token.indexOf('.')));
    }

    @Test
    public void multipleAudiencesRequireMatchingAuthorizedParty() throws Exception {
        claims.putArray("aud").add("test-client").add("another-client");
        rejectToken(token());
        claims.put("azp", "test-client");
        assertEquals("aa@gmail.com", oauth.verifyIdToken(token(), "expected-nonce").email());
    }

    @Test
    public void rejectsMissingConfigurationAndNonLocalHttpRedirect() {
        assertFalse(new GoogleOAuthUtil(null, null, null).isConfigured());
        assertFalse(new GoogleOAuthUtil("client", "secret", "http://example.com/auth/google/callback").isConfigured());
        assertTrue(new GoogleOAuthUtil("client", "secret", "https://example.com/auth/google/callback").isConfigured());
    }

    private void rejectToken(String token) throws Exception {
        try {
            oauth.verifyIdToken(token, "expected-nonce");
            fail("Expected invalid Google identity");
        } catch (IllegalArgumentException expected) {
            assertNotNull(expected.getMessage());
        }
    }

    private String token() throws Exception {
        String header = encode("{\"alg\":\"RS256\",\"kid\":\"test-key\"}".getBytes(StandardCharsets.UTF_8));
        String payload = encode(JSON.writeValueAsBytes(claims));
        String body = header + "." + payload;
        Signature signer = Signature.getInstance("SHA256withRSA");
        signer.initSign(keys.getPrivate());
        signer.update(body.getBytes(StandardCharsets.US_ASCII));
        return body + "." + encode(signer.sign());
    }

    private static String encode(byte[] value) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(value);
    }

    private static byte[] unsigned(byte[] bytes) {
        if (bytes[0] == 0) return java.util.Arrays.copyOfRange(bytes, 1, bytes.length);
        return bytes;
    }
}
