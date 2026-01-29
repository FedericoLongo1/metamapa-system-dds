package ar.edu.utn.frba.dds.auth.utils;

import ar.edu.utn.frba.dds.auth.models.dto.OAuth.AuthenticatedUser;
import ar.edu.utn.frba.dds.auth.models.dto.OAuth.OAuth2Provider;
import com.auth0.jwk.Jwk;
import com.auth0.jwk.JwkProvider;
import com.auth0.jwk.UrlJwkProvider;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.SignatureVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.auth0.jwt.interfaces.JWTVerifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import java.net.URL;
import java.security.interfaces.RSAPublicKey;
import java.util.HashMap;
import java.util.Map;


@Service
public class IdTokenValidator {
  // mapear providers TODO: agregar facebook (?

  // Map<Issuer, <Id, JWKS>>
  private final Map<String, OAuth2Provider> providers = new HashMap<>();

  public IdTokenValidator(@Value("${app.oauth2.google.client-id}") String googleClientId,
                          @Value("${app.oauth2.google.jwks-uri}") String googleJwksUri,
                          @Value("${app.oauth2.google.issuer}") String googleIssuer) {
    providers.put(googleIssuer, new OAuth2Provider(googleClientId, googleJwksUri));
  }

  public AuthenticatedUser validateToken(String idToken) {
    try {
      DecodedJWT jwt = JWT.decode(idToken);
      String issuer = jwt.getIssuer();
      OAuth2Provider provider = providers.get(issuer);

      if (provider == null) {
      throw new BadCredentialsException("Provider desconocido");
      }

      // Descargar el JWKS y obtener la clave pública
      JwkProvider jwkProvider = new UrlJwkProvider(new URL(provider.getJwksUri()));
      Jwk jwk = jwkProvider.get(jwt.getKeyId());
      Algorithm algorithm = Algorithm.RSA256((RSAPublicKey) jwk.getPublicKey(), null);

      // Verificar la firma, emisor y audiencia
      JWTVerifier verifier = JWT.require(algorithm)
          .withIssuer(issuer)
          .withAudience(provider.getClientId())
          .acceptLeeway(60L) // 60 segundos de tolerancia para la validación del TOKEN
          .build();

      DecodedJWT verifiedJwt = verifier.verify(idToken);

      // Extraer la información del usuario del token
      String sub = verifiedJwt.getSubject();
      String issuerUser = verifiedJwt.getIssuer();
      String provider_id = issuerUser + ":" + sub;
      String email = verifiedJwt.getClaim("email").asString();
      String nombre = verifiedJwt.getClaim("given_name").asString();
      String apellido = verifiedJwt.getClaim("family_name").asString();

      return new AuthenticatedUser(email, nombre, apellido, provider_id);

    } catch (Exception e) {
      throw new BadCredentialsException("Invalid ID Token: " + e.getMessage(), e);
    }
  }
}
