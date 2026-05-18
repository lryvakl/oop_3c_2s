package com.testing.util;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.testing.config.AppConfig;
import com.testing.model.User;

import java.util.Date;

public final class JwtUtil {
    private static final Algorithm ALG = Algorithm.HMAC256(AppConfig.get("jwt.secret"));
    private static final String ISS = AppConfig.get("jwt.issuer");
    private static final long TTL_MS = AppConfig.getInt("jwt.ttlMinutes") * 60_000L;
    private static final JWTVerifier VERIFIER = JWT.require(ALG).withIssuer(ISS).build();

    private JwtUtil() {}

    public static String issue(User u) {
        return JWT.create()
                .withIssuer(ISS)
                .withSubject(String.valueOf(u.getId()))
                .withClaim("username", u.getUsername())
                .withClaim("role", u.getRole().name())
                .withIssuedAt(new Date())
                .withExpiresAt(new Date(System.currentTimeMillis() + TTL_MS))
                .sign(ALG);
    }

    public static DecodedJWT verify(String token) { return VERIFIER.verify(token); }
}
