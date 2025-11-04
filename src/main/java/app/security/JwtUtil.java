package app.security;

import app.entities.AppUser.Role;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {

    private static final Logger logger = LoggerFactory.getLogger(JwtUtil.class);

    // Try to read from environment; fall back to default
    private static final String ENV_SECRET = "SUPER_SECRET_KEY_CHANGE_ME_1234567890123456"; //System.getenv("JWT_SECRET");
    private static final String DEFAULT_SECRET =
            "mySuperSecretKeyForJwtShouldBeAtLeast32BytesLong!";

    private static final long EXPIRATION_TIME = 1000 * 60 * 60; // 1 hour
    private final Key key;

    public JwtUtil() {
        String secretToUse;

        if (ENV_SECRET == null || ENV_SECRET.isBlank()) {
            logger.warn("⚠️  JWT_SECRET environment variable not found. Using default secret key!");
            secretToUse = DEFAULT_SECRET;
        } else {
            secretToUse = ENV_SECRET;
        }

        // ✅ Use raw bytes, not Base64 decode — avoids bad padding errors
        this.key = Keys.hmacShaKeyFor(secretToUse.getBytes(StandardCharsets.UTF_8));
    }

    // === Generate Token ===
    public String generateToken(String username, Role role) {
        return Jwts.builder()
                .setSubject(username)
                .claim("role", role.name())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    // === Validate Token ===
    public Jws<Claims> validateToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token);
    }

    public String extractUsername(String token) {
        return validateToken(token).getBody().getSubject();
    }

    public String extractRole(String token) {
        return validateToken(token).getBody().get("role", String.class);
    }
}
