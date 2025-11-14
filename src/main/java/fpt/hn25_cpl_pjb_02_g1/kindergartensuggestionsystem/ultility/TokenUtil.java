package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.ultility;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.auth0.jwt.interfaces.JWTVerifier;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.config.JwtConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Date;

@RequiredArgsConstructor
@Component
public class TokenUtil {

    private final JwtConfig jwtConfig;

    public String generateToken(Integer schoolId) {
        return JWT.create()
                .withSubject(String.valueOf(schoolId))
                .withExpiresAt(new Date(System.currentTimeMillis() + jwtConfig.getExpirationTime()))
                .sign(Algorithm.HMAC256(jwtConfig.getSecretKey()));
    }

    public Integer validateToken(String token) {
        try {
            JWTVerifier verifier = JWT.require(Algorithm.HMAC256(jwtConfig.getSecretKey())).build();
            DecodedJWT decodedJWT = verifier.verify(token);
            return Integer.parseInt(decodedJWT.getSubject());
        } catch (JWTVerificationException | NumberFormatException e) {
            return null; // Invalid or expired token
        }
    }
}
