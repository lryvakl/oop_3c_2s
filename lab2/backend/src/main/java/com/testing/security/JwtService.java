package com.testing.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.testing.config.AppProperties;
import com.testing.entity.User;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Date;

@Service
public class JwtService {

    private final AppProperties props;
    private final Algorithm algorithm;

    public JwtService(AppProperties props) {
        this.props = props;
        this.algorithm = Algorithm.HMAC256(props.getJwt().getSecret());
    }

    public String issue(User user) {
        Instant now = Instant.now();
        return JWT.create()
                .withIssuer(props.getJwt().getIssuer())
                .withSubject(String.valueOf(user.getId()))
                .withClaim("username", user.getUsername())
                .withClaim("role", user.getRole().name())
                .withIssuedAt(Date.from(now))
                .withExpiresAt(Date.from(now.plusSeconds(props.getJwt().getTtlSeconds())))
                .sign(algorithm);
    }

    public String secret() {
        return props.getJwt().getSecret();
    }

    public String issuer() {
        return props.getJwt().getIssuer();
    }
}
