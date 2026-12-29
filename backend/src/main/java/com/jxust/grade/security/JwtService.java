package com.jxust.grade.security;

import com.jxust.grade.model.SysUser;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtService {
    private final SecretKey key;
    private final long expirationMillis;
    public JwtService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.expiration-minutes}") long expirationMinutes) {
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        this.expirationMillis = expirationMinutes * 60_000;
    }
    public String createToken(SysUser user) {
        Date now = new Date();
        return Jwts.builder().subject(user.getUsername()).claim("uid", user.getId())
                .claim("role", user.getRole()).claim("name", user.getRealName())
                .issuedAt(now).expiration(new Date(now.getTime() + expirationMillis))
                .signWith(key).compact();
    }
    public Claims parse(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }
}
