package ar.edu.utn.frba.dds.auth.controllers;


import ar.edu.utn.frba.dds.auth.exceptions.NotFoundException;
import ar.edu.utn.frba.dds.auth.models.dto.AuthResponseDTO;
import ar.edu.utn.frba.dds.auth.models.dto.CrearUsuarioDTO;
import ar.edu.utn.frba.dds.auth.models.dto.OAuth.AuthenticatedUser;
import ar.edu.utn.frba.dds.auth.models.dto.OAuth.IdTokenRequest;
import ar.edu.utn.frba.dds.auth.models.dto.RefreshRequest;
import ar.edu.utn.frba.dds.auth.models.dto.RegisterResponse;
import ar.edu.utn.frba.dds.auth.models.dto.RolesPermisosDTO;
import ar.edu.utn.frba.dds.auth.models.dto.TokenResponse;
import ar.edu.utn.frba.dds.auth.services.LoginService;
import ar.edu.utn.frba.dds.auth.utils.IdTokenValidator;
import ar.edu.utn.frba.dds.auth.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;

import org.antlr.v4.runtime.Token;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.security.interfaces.RSAPublicKey;
import java.util.Map;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

  // private static final Logger log = LoggerFactory.getLogger(AuthController.class);
  private final LoginService loginService;
  private final IdTokenValidator idTokenValidator;

  public AuthController(LoginService loginService, IdTokenValidator idTokenValidator){
    this.loginService = loginService;
    this.idTokenValidator = idTokenValidator;
  }

  @PostMapping
  public ResponseEntity<AuthResponseDTO> loginApi(@RequestBody Map<String, String> credentials) {
    try {
      String email = credentials.get("email");
      String password = credentials.get("password");

      // Validación básica de credenciales
      if (email == null || email.trim().isEmpty() ||
          password == null || password.trim().isEmpty()) {
        return ResponseEntity.badRequest().build();
      }

      // Autenticar usuario usando el LoginService
      loginService.autenticarUsuario(email, password);

      // Generar tokens
      String accessToken = loginService.generarAccessToken(email);
      String refreshToken = loginService.generarRefreshToken(email);

      AuthResponseDTO response = AuthResponseDTO.builder()
          .accessToken(accessToken)
          .refreshToken(refreshToken)
          .build();

     // log.info("El usuario {} está logueado. El token generado es {}", username, accessToken);

      return ResponseEntity.ok(response);
    } catch (NotFoundException e) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    } catch (Exception e) {
      return ResponseEntity.badRequest().build();
    }
  }

  @PostMapping("/oauth-login")
  public ResponseEntity<AuthResponseDTO> ssoLogin(@RequestBody IdTokenRequest idTokenRequest) {

    try {
      AuthenticatedUser user = idTokenValidator.validateToken(idTokenRequest.getId_token());

      loginService.findOrCreateUser(user);

      String accessToken = loginService.generarAccessToken(user.getEmail());
      String refreshToken = loginService.generarRefreshToken(user.getEmail());

      AuthResponseDTO response = AuthResponseDTO.builder()
          .accessToken(accessToken)
          .refreshToken(refreshToken)
          .build();

      return ResponseEntity.ok(response);

    } catch (Exception e) {
      return ResponseEntity.badRequest().build();
    }
  }


    @PostMapping("/register")
  public RegisterResponse registrarUsuario(@RequestBody CrearUsuarioDTO nuevoUsuario){
    return this.loginService.registrarUsuario(nuevoUsuario);
  }

  @PostMapping("/refresh")
  public ResponseEntity<TokenResponse> refresh(@RequestBody RefreshRequest request) {
    try {
      String username = JwtUtil.validarToken(request.getRefreshToken());

      // Validar que el token sea de tipo refresh
      Claims claims = Jwts.parserBuilder()
          .setSigningKey(JwtUtil.getKeys().getPrivate())
          .build()
          .parseClaimsJws(request.getRefreshToken())
          .getBody();

      if (!"refresh".equals(claims.get("type"))) {
        return ResponseEntity.badRequest().build();
      }

      String newAccessToken = JwtUtil.generarAccessToken(username);
      TokenResponse response = new TokenResponse(newAccessToken, request.getRefreshToken());

      return ResponseEntity.ok(response);
    } catch (Exception e) {
      return ResponseEntity.badRequest().build();
    }
  }

  @GetMapping("/user/roles-permisos")
  public ResponseEntity<RolesPermisosDTO> getUserRolesAndPermissions(Authentication authentication) {
    try {
      String email = authentication.getName();
      RolesPermisosDTO response = loginService.obtenerRolesYPermisosUsuario(email);
      return ResponseEntity.ok(response);
    } catch (NotFoundException e) {
      //log.error("Usuario no encontrado", e);
      return ResponseEntity.notFound().build();
    } catch (Exception e) {
     // log.error("Error al obtener roles y permisos del usuario", e);
      return ResponseEntity.badRequest().build();
    }
  }


  // Cualquier resource server le va a pasar el token que le llega por header y va a verificar que sea valido
  @GetMapping("/publicKey")
  public Map<String, Object> getPublicKey() {
    // 1. Construye una llave RSA en formato JWK
    RSAKey key = new RSAKey.Builder((RSAPublicKey) JwtUtil.getKeys().getPublic())
        .keyID("una-id-unica-para-la-llave") // Key ID opcional pero recomendado
        .build();

    // 2. Crea un JWKSet que contenga esa llave
    JWKSet jwkSet = new JWKSet(key);

    // 3. Devuelve el JWKSet como un mapa para que se serialize a JSON
    return jwkSet.toJSONObject();
  }
}