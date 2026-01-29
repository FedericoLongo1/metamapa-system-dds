package ar.edu.utn.frba.dds.fuentedinamicaservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                            // Regla más específica para el POST
                            //.requestMatchers(HttpMethod.POST, "/hechos").permitAll()

                            // Reglas generales para el resto de rutas públicas
                            .requestMatchers("/public/**", "/css/**", "/js/**", "/images/**", "/hechos/**",
                                    "/hechos/paginados", "/hechos/hechosActualizados", "/categorias", "/solicitud"
                            , "/solicitudModificacion/**", "/solicitudesPendientes", "/estadoSolicitud", "/multimediaHechoModificado/**"
                            , "/hechosPendientes").permitAll()

                            // Cualquier otra solicitud requiere autenticación
                            .anyRequest().authenticated()
                                  )
          .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));

    return http.build();
  }
}