package ra.project.rikkei_bank_project.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;

@Service
public class JwtService {
    private final byte[] signingKey;
    private final long accessExpirationMillis;

    public JwtService(
            @Value("${application.security.jwt.secret-key}") String secretKey,
            @Value("${application.security.jwt.expiration}") long accessExpirationMillis) {
        this.signingKey = sha256(secretKey);
        this.accessExpirationMillis = accessExpirationMillis;
    }

    public String generateToken(UserDetails userDetails) {
        Instant now = Instant.now();
        String header = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";
        String payload = "{\"sub\":\"" + jsonEscape(userDetails.getUsername()) + "\","
                + "\"iat\":" + now.getEpochSecond() + ","
                + "\"exp\":" + now.plusMillis(accessExpirationMillis).getEpochSecond() + "}";
        return encode(header, payload);
    }

    public String extractUsername(String token) {
        return readStringClaim(token, "sub");
    }

    public Instant extractExpiration(String token) {
        return Instant.ofEpochSecond(Long.parseLong(readNumberClaim(token, "exp")));
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        try {
            return extractUsername(token).equals(userDetails.getUsername())
                    && extractExpiration(token).isAfter(Instant.now())
                    && verifySignature(token);
        } catch (Exception ex) {
            return false;
        }
    }

    private String encode(String header, String payload) {
        String unsigned = base64Url(header.getBytes(StandardCharsets.UTF_8))
                + "." + base64Url(payload.getBytes(StandardCharsets.UTF_8));
        return unsigned + "." + base64Url(hmac(unsigned));
    }

    private String readPayload(String token) {
        try {
            String[] parts = token.split("\\.");
            return new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
        } catch (Exception ex) {
            throw new IllegalArgumentException("Invalid token", ex);
        }
    }

    private boolean verifySignature(String token) {
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            return false;
        }
        String unsigned = parts[0] + "." + parts[1];
        return MessageDigest.isEqual(base64Url(hmac(unsigned)).getBytes(StandardCharsets.UTF_8),
                parts[2].getBytes(StandardCharsets.UTF_8));
    }

    private byte[] hmac(String value) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(signingKey, "HmacSHA256"));
            return mac.doFinal(value.getBytes(StandardCharsets.UTF_8));
        } catch (Exception ex) {
            throw new IllegalStateException("Could not sign JWT", ex);
        }
    }

    private byte[] sha256(String value) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
        } catch (Exception ex) {
            throw new IllegalStateException("Could not derive signing key", ex);
        }
    }

    private String base64Url(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String readStringClaim(String token, String claim) {
        String payload = readPayload(token);
        String marker = "\"" + claim + "\":\"";
        int start = payload.indexOf(marker);
        if (start < 0) {
            throw new IllegalArgumentException("Missing claim");
        }
        start += marker.length();
        int end = payload.indexOf('"', start);
        return payload.substring(start, end).replace("\\\"", "\"").replace("\\\\", "\\");
    }

    private String readNumberClaim(String token, String claim) {
        String payload = readPayload(token);
        String marker = "\"" + claim + "\":";
        int start = payload.indexOf(marker);
        if (start < 0) {
            throw new IllegalArgumentException("Missing claim");
        }
        start += marker.length();
        int end = start;
        while (end < payload.length() && Character.isDigit(payload.charAt(end))) {
            end++;
        }
        return payload.substring(start, end);
    }

    private String jsonEscape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
