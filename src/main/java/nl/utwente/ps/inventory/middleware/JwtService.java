package nl.utwente.ps.inventory.middleware;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import nl.utwente.ps.inventory.api.exception.JwtTokenException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.security.SecureRandom;
import java.util.Date;
import java.util.Timer;
import java.util.TimerTask;

@Service
public class JwtService {

    private final SecureRandom random = new SecureRandom();
    @Value("${security.jwt.expiration-time}")
    private long jwtExpiration;
    @Value("${security.jwt.reset-password.expiration-time}")
    private long resetPasswordExpiration;
    @Value("${security.jwt.one-time-password.expiration-time}")
    private long oneTimePasswordExpiration;
    @Value("${security.jwt.key-rotation-interval}")
    private long keyRotationInterval;
    private volatile SecretKey currentKey;
    private volatile SecretKey previousKey;

    @PostConstruct
    public void initKey() {
        rotateKey();
        scheduleKeyRotation();
    }

    private void rotateKey() {
        SecretKey newKey = generateKey();
        if (currentKey != null) {
            previousKey = currentKey; // Save previous key
        }
        currentKey = newKey;
    }

    private void scheduleKeyRotation() {
        Timer timer = new Timer(true);
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                rotateKey();
            }
        }, keyRotationInterval, keyRotationInterval);
    }

    private SecretKey generateKey() {
        byte[] keyBytes = new byte[32];
        random.nextBytes(keyBytes);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    private SecretKey getCurrentKey() {
        return currentKey;
    }

    private SecretKey getPreviousKey() {
        if (previousKey == null) {
            return currentKey;
        }
        return previousKey;
    }

    private Date getExpireDate(long expirationTime) {
        Date currentDate = new Date();
        return new Date(currentDate.getTime() + expirationTime);
    }

    public String generateToken(String email) {
        return generateJwtToken(email, jwtExpiration);
    }

    public String generateResetPasswordToken(String email) {
        return generateJwtToken(email, resetPasswordExpiration);
    }

    /**
     * Generates a JWT token, used for user authentication
     *
     * @param email      the email of the user who requests this token
     * @param expiration the expiration time of the token
     * @return the generated JWT token
     */
    private String generateJwtToken(String email, long expiration) {
        Date expireDate = getExpireDate(expiration);

        SecretKey key = getCurrentKey();
        return Jwts.builder()
                .subject(email)
                .issuedAt(new Date())
                .expiration(expireDate)
                .signWith(key)
                .compact();
    }

    /**
     * Generates a 4-digit number, used for one time password login
     *
     * @return the generated 4-digit one time password
     */
    public OtpExpirationMapping generateOneTimePassword() {
        Date expireDate = getExpireDate(oneTimePasswordExpiration);
        return new OtpExpirationMapping(random.nextInt(1000, 9999), expireDate);
    }

    public String getEmailFromJWT(String token) {
        try {
            return findEmailInJwtToken(token, getCurrentKey());
        } catch (JwtException e) {
            // Try previous key if the current key fails
            try {
                return findEmailInJwtToken(token, getPreviousKey());
            } catch (JwtException ignored) {
                throw new JwtTokenException();
            }
        }
    }

    /**
     * Validates the given token and finds the email of the user
     *
     * @param token the JWT token
     * @param key   the key to validate the token with
     * @return the email of the user to whom this token belongs to
     */
    private String findEmailInJwtToken(String token, SecretKey key) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    /**
     * Validates the one time password token, by checking if the expiration has expired
     *
     * @param otpExpirationMapping the expiration mapping containing the expiration date
     * @return if the one time password token is valid
     */
    public boolean validateOneTimePassword(OtpExpirationMapping otpExpirationMapping) {
        Date currentDate = new Date();
        return currentDate.before(otpExpirationMapping.expirationDate);
    }

    public boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (JwtException e) {
            throw new JwtTokenException();
        }
    }

    /**
     * Parse the JWT token to validate it
     *
     * @param token the JWT token
     */
    private void parseToken(String token) {
        try {
            Jwts.parser().verifyWith(getCurrentKey()).build().parseSignedClaims(token).getPayload();
        } catch (JwtException e) {
            // Try previous key if the current key fails
            try {
                Jwts.parser().verifyWith(getPreviousKey()).build().parseSignedClaims(token).getPayload();
            } catch (JwtException ignored) {
                throw e;
            }
        }
    }

    public record OtpExpirationMapping(Integer otp, Date expirationDate) {
    }

}
