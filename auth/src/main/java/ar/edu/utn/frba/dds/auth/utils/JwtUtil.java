package ar.edu.utn.frba.dds.auth.utils;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.Getter;

import java.security.Key;
import java.security.KeyPair;
import java.util.Date;

public class JwtUtil {
  @Getter

  private static final KeyPair keys = Keys.keyPairFor(SignatureAlgorithm.RS256);

 // private static final Key key = Keys.secretKeyFor(SignatureAlgorithm.HS256);

  private static final long ACCESS_TOKEN_VALIDITY = 15 * 60 * 1000; // 15 min
  private static final long REFRESH_TOKEN_VALIDITY = 7 * 24 * 60 * 60 * 1000; // 7 días

  public static String generarAccessToken(String email) {
    return Jwts.builder()
        .setSubject(email)
        .setIssuer("auth-server")
        .setExpiration(new Date(System.currentTimeMillis() + ACCESS_TOKEN_VALIDITY))
        .signWith(keys.getPrivate())
        .compact();
  }

  public static String generarRefreshToken(String email) {
    return Jwts.builder()
        .setSubject(email)
        .setIssuer("auth-server")
        .setExpiration(new Date(System.currentTimeMillis() + REFRESH_TOKEN_VALIDITY))
        .claim("type", "refresh") // diferenciamos refresh del access
        .signWith(keys.getPrivate())
        .compact();
  }

  public static String validarToken(String token) {
    return Jwts.parserBuilder()
        .setSigningKey(keys.getPublic())
        .build()
        .parseClaimsJws(token)
        .getBody()
        .getSubject();
  }

  public static String publicKey() {
    return keys.getPublic().toString();
  }
}
