package ar.edu.utn.frba.dds.generadordepantallas.providers; // O donde prefieras poner tus clases de config

import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.auth.AuthResponseDTO;
import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.auth.RolesPermisosDTO;
import ar.edu.utn.frba.dds.generadordepantallas.models.dto.output.IdTokenRequest;
import ar.edu.utn.frba.dds.generadordepantallas.services.GestionUsuarioService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.servlet.FlashMap;
import org.springframework.web.servlet.support.SessionFlashMapManager;
import reactor.core.publisher.Mono;

import java.io.IOException;


@Component
public class CustomAuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

  // Usamos FlashMapManager para gestionar los flash attributes de forma manual
  private final SessionFlashMapManager flashMapManager = new SessionFlashMapManager();

  @Value("${auth.service.url}")
  private String authServerBaseUrl;
  private WebClient webClient;
  private GestionUsuarioService externalAuthService;

  public CustomAuthenticationSuccessHandler(GestionUsuarioService gestionUsuarioService) {
    this.webClient = WebClient.builder().build();
    this.externalAuthService = gestionUsuarioService;
  }


  @Override
  public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                      Authentication authentication) throws IOException, ServletException {

    if (authentication instanceof OAuth2AuthenticationToken) {
      OAuth2AuthenticationToken oauthToken = (OAuth2AuthenticationToken) authentication;
      OAuth2User principal = oauthToken.getPrincipal();

      OidcUser oidcUser = (OidcUser) oauthToken.getPrincipal();
      String idTokenValue = oidcUser.getIdToken().getTokenValue();


      if (idTokenValue != null) {
        // Realizar la llamada a tu servidor de autenticación para obtener tus tokens
        IdTokenRequest body = new IdTokenRequest(idTokenValue);
        try {

          AuthResponseDTO authResponse = webClient.post()
              .uri(authServerBaseUrl + "/auth/oauth-login")
              .bodyValue(body)
              .retrieve()
              .onStatus(HttpStatusCode::is4xxClientError, clientResponse ->
                  Mono.error(new RuntimeException("Client-side error from auth server: " + clientResponse.statusCode()))
              )
              .onStatus(HttpStatusCode::is5xxServerError, clientResponse ->
                  Mono.error(new RuntimeException("Server-side error from auth server: " + clientResponse.statusCode()))
              )
              .bodyToMono(AuthResponseDTO.class)
              .block();

          if (authResponse == null) {
            throw new BadCredentialsException("Error generando tokens para usuario autenticado por SSO");
          }

          request.getSession().setAttribute("accessToken", authResponse.getAccessToken());
          request.getSession().setAttribute("refreshToken", authResponse.getRefreshToken());
          request.getSession().setAttribute("email", principal.getAttribute("email"));

          RolesPermisosDTO rolesYPermisos = this.externalAuthService.getRolesPermisos(authResponse.getAccessToken());

          request.getSession().setAttribute("id", rolesYPermisos.getId());
          request.getSession().setAttribute("nombre", rolesYPermisos.getNombre());
          request.getSession().setAttribute("apellido", rolesYPermisos.getApellido());
          request.getSession().setAttribute("rol", rolesYPermisos.getRol());
          request.getSession().setAttribute("permisos", rolesYPermisos.getPermisos());
         //TODO borrar request.getSession().setAttribute("image", principal.getAttribute("picture"));


          FlashMap flashMap = new FlashMap();
          flashMap.put("success", "Bienvenido, " + request.getSession().getAttribute("nombre") + " " + request.getSession().getAttribute("apellido"));

          // Guardamos el FlashMap en la sesión para que sobreviva a la redirección
          flashMapManager.saveOutputFlashMap(flashMap, request, response);

          // Opcional: define aquí la URL por defecto si no hay una "página guardada"
          setDefaultTargetUrl("/");

          super.onAuthenticationSuccess(request, response, authentication);

        } catch (RuntimeException e){

          if (request.getSession(false) != null) {
            request.getSession().invalidate();
          }

          // B) Add an error message to a FlashAttribute to survive the redirect
          FlashMap flashMap = new FlashMap();
          flashMap.put("error", "Fallo en el inicio de sesión con " + oauthToken.getAuthorizedClientRegistrationId() + " porque el usuario ya existe");
          flashMapManager.saveOutputFlashMap(flashMap, request, response);

          // Ejemplo de Java
          Long tiempoServidorMs = System.currentTimeMillis();
          System.out.println("⏰ Tiempo actual del servidor (ms): " + tiempoServidorMs);

          System.out.println("Claim iat (Emitido en): " + ((OidcUser) oauthToken.getPrincipal()).getIssuedAt().getEpochSecond());
          System.out.println("Claim exp (Expira en): " + ((OidcUser) oauthToken.getPrincipal()).getExpiresAt().getEpochSecond());



          response.sendRedirect("/login?error");
        } catch (Exception e) {
          if (request.getSession(false) != null) {
            request.getSession().invalidate();
          }

          // B) Add an error message to a FlashAttribute to survive the redirect
          FlashMap flashMap = new FlashMap();
          flashMap.put("error", "Fallo en el inicio de sesión con " + oauthToken.getAuthorizedClientRegistrationId() + " porque el usuario ya existe");
          flashMapManager.saveOutputFlashMap(flashMap, request, response);

          response.sendRedirect("/login?error");
      }
      } else {

      FlashMap flashMap = new FlashMap();
      flashMap.put("success", "Bienvenido, " + request.getSession().getAttribute("nombre") + " " + request.getSession().getAttribute("apellido"));

      // Guardamos el FlashMap en la sesión para que sobreviva a la redirección
      flashMapManager.saveOutputFlashMap(flashMap, request, response);

      setDefaultTargetUrl("/");

      //Llamo al método original para que continúe con la redirección
      super.onAuthenticationSuccess(request, response, authentication);
    }
  }
}
}