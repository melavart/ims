package nl.utwente.ps.inventory.middleware;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.security.SecureRandom;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;

@Service
public class JwtService {

    @Value("${security.jwt.expiration-time}")
    private long jwtExpiration;

    @Value("${security.jwt.reset-password.expiration-time}")
    private long resetPasswordExpiration;

    @Value("${security.jwt.one-time-password.expiration-time}")
    private long oneTimePasswordExpiration;

    @Value("${security.jwt.key-rotation-interval}")
    private long keyRotationInterval;

    private volatile SecretKey currentKey;
    private final Queue<SecretKey> oldKeys = new ConcurrentLinkedQueue<>();
    private final SecureRandom random = new SecureRandom();

    @PostConstruct
    public void initKey() {
        rotateKey();
        scheduleKeyRotation();
    }

    private void rotateKey() {
        SecretKey newKey = generateKey();
        if (currentKey != null) {
            oldKeys.add(currentKey); // Save previous key
        }
        currentKey = newKey;

        // Limit old keys storage to avoid memory issues
        while (oldKeys.size() > 5) { // Keep last 5 keys
            oldKeys.poll();
        }
    }
    private void scheduleKeyRotation() {
        Timer timer = new Timer(true);
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                rotateKey();
            }
        }, keyRotationInterval, keyRotationInterval);}

    private SecretKey generateKey() {
        byte[] keyBytes = new byte[32];
        random.nextBytes(keyBytes);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    private SecretKey getCurrentKey() {
        return currentKey;
    }

    private Date getExpireDate(long expirationTime) {
        Date currentDate = new Date();
        return new Date(currentDate.getTime() + expirationTime);
    }

    public String generateToken(String email) {
        Date expireDate = getExpireDate(jwtExpiration);

        SecretKey key = getCurrentKey();
        return Jwts.builder()
                .subject(email)
                .issuedAt(new Date())
                .expiration(expireDate)
                .signWith(key)
                .compact();
    }

    public String generateResetPasswordToken(String email) {
        Date expireDate = getExpireDate(resetPasswordExpiration);

        SecretKey key = getCurrentKey();
        return Jwts.builder()
                .subject(email)
                .issuedAt(new Date())
                .expiration(expireDate)
                .signWith(key)
                .compact();
    }

    public OtpExpirationMapping generateOneTimePassword() {
        Date expireDate = getExpireDate(oneTimePasswordExpiration);
        return new OtpExpirationMapping(random.nextInt(9999), expireDate);
    }

    public String getEmailFromJWT(String token) {
        try {
            Claims claims = getClaimsFromJWT(token);
            return claims.getSubject();
        } catch (JwtException e) {
            throw new AuthenticationCredentialsNotFoundException("Invalid or expired JWT");
        }
    }

    private Claims getClaimsFromJWT (String token) {
        try {
            return Jwts.parser()
                    .verifyWith(getCurrentKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (JwtException e) {
            for (SecretKey oldKey : oldKeys) {
                try {
                    return Jwts.parser()
                            .verifyWith(oldKey)
                            .build()
                            .parseSignedClaims(token)
                            .getPayload();
                } catch (JwtException ignored) {
                }
            }
            throw e;
        }
    }

    public boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (JwtException e) {
            throw new AuthenticationCredentialsNotFoundException("Invalid or expired JWT");
        }
    }

    public boolean validateOneTimePassword(OtpExpirationMapping otpExpirationMapping) {
        Date currentDate = new Date();
        return otpExpirationMapping.expirationDate.before(currentDate);
    }

    private void parseToken(String token) {
        try {
            Jwts.parser().verifyWith(currentKey).build().parseSignedClaims(token).getPayload();
        } catch (JwtException e) {
            // Try old keys if the current key fails
            for (SecretKey oldKey : oldKeys) {
                try {
                    Jwts.parser().verifyWith(oldKey).build().parseSignedClaims(token).getPayload();
                } catch (JwtException ignored) {
                }
            }
            throw e;
        }
    }

    public record OtpExpirationMapping(Integer otp, Date expirationDate) {};

}
