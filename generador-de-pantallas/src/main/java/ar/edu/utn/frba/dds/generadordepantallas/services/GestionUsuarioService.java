package ar.edu.utn.frba.dds.generadordepantallas.services;


import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.auth.AuthResponseDTO;
import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.auth.CrearUsuarioDTO;
import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.auth.RegisterResponse;
import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.auth.RolesPermisosDTO;
import ar.edu.utn.frba.dds.generadordepantallas.services.internal.WebApiCallerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.Map;

@Service
public class GestionUsuarioService {
  private final WebClient webClient;
  private final WebApiCallerService webApiCallerService;
  private final String authServiceUrl;

  @Autowired
  public GestionUsuarioService( WebApiCallerService webApiCallerService, @Value("${auth.service.url}") String authServiceUrl) {
    this.webClient = WebClient.builder().build();
    this.webApiCallerService = webApiCallerService;
    this.authServiceUrl = authServiceUrl;
  }

  public AuthResponseDTO login(String email, String password) {
    try {
      AuthResponseDTO response = webClient
          .post()
          .uri(authServiceUrl + "/auth")
          .bodyValue(Map.of(
              "email", email,
              "password", password
          ))
          .retrieve()
          .bodyToMono(AuthResponseDTO.class)
          .block();
      return response;
    } catch (WebClientResponseException e) {
      // log.error(e.getMessage());
      if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
        // Login fallido - credenciales incorrectas
        return null;
      }
      // Otros errores HTTP
      throw new RuntimeException("Error en el servicio de autenticación: " + e.getMessage(), e);
    } catch (Exception e) {
      throw new RuntimeException("Error de conexión con el servicio de autenticación: " + e.getMessage(), e);
    }
  }

  public RegisterResponse register(CrearUsuarioDTO nuevoUsuario) {
    try {

      //TODO: verificar que la contraseña coincida con la confirmPassword
      RegisterResponse response = webClient
          .post()
          .uri(authServiceUrl + "/auth/register")
          .bodyValue(Map.of(
              "nombre", nuevoUsuario.getNombre(),
              "apellido", nuevoUsuario.getApellido(),
              "email", nuevoUsuario.getEmail(),
              "contrasenia", nuevoUsuario.getContrasenia()
          ))
          .retrieve()
          .bodyToMono(RegisterResponse.class)
          .block();
      return response;
    } catch (WebClientResponseException e) {
      // log.error(e.getMessage());
      if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
        // Login fallido - credenciales incorrectas
        return null;
      }
      // Otros errores HTTP
      throw new RuntimeException("Error en el servicio de autenticación: " + e.getMessage(), e);
    } catch (Exception e) {
      throw new RuntimeException("Error de conexión con el servicio de autenticación: " + e.getMessage(), e);
    }
  }

  public RolesPermisosDTO getRolesPermisos(String accessToken) {
    try {
      RolesPermisosDTO response = webApiCallerService.getWithAuth(
          authServiceUrl + "/auth/user/roles-permisos",
          accessToken,
          RolesPermisosDTO.class
      );
      return response;
    } catch (Exception e) {
      // log.error(e.getMessage());
      throw new RuntimeException("Error al obtener roles y permisos: " + e.getMessage(), e);
    }
  }

}
