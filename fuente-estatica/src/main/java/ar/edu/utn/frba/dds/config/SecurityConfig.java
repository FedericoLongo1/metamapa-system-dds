package ar.edu.utn.frba.dds.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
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
            .requestMatchers("/public/**" , "/css/**", "/js/**", "/images/**", "/hechos/**", "/archivo").permitAll() //TODO ver que rutas permitir de manera publica
            .anyRequest().authenticated() // Requiere autenticación para CUALQUIER endpoint
        )

        // Validar las tokens automaticamentea traves de la clave publica que va solicitar
        .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));


    return http.build();
  }
}