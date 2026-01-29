package ar.edu.utn.frba.dds.generadordepantallas.config;

import ar.edu.utn.frba.dds.generadordepantallas.providers.CustomAuthenticationSuccessHandler;
import ar.edu.utn.frba.dds.generadordepantallas.providers.CustomAuthProvider;
//import ar.edu.utn.frba.dds.generadordepantallas.services.CustomOAuth2UserService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

@EnableMethodSecurity(prePostEnabled = true)
@Configuration
public class SecurityConfig {

  private final CustomAuthenticationSuccessHandler customAuthenticationSuccessHandler;
  //private final CustomOAuth2UserService customOAuth2UserService;


  public SecurityConfig(CustomAuthenticationSuccessHandler customAuthenticationSuccessHandler) {
    this.customAuthenticationSuccessHandler = customAuthenticationSuccessHandler;
    //this.customOAuth2UserService = customOAuth2UserService;
  }

  @Bean
    public AuthenticationManager authManager(HttpSecurity http, CustomAuthProvider provider) throws Exception {
      return http.getSharedObject(AuthenticationManagerBuilder.class)
          .authenticationProvider(provider)
          .build();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
      http
          .csrf(AbstractHttpConfigurer::disable) //Desactivo cross site para poder hacer el post de registro
          .authorizeHttpRequests(auth -> auth
              // Recursos estáticos y login público
              .requestMatchers("/","/login/**", "/register", "/hechos/{id}", "/coleccion"
                  , "/coleccion/{id}", "/solicitarEliminacion", "/css/**"
                  , "/js/**", "/images/**","/oauth2/**", "/login/oauth2/**",
                      "/hechos", "/editarColeccion/**", "/subirHechoCSV").permitAll()

              //.requestMatchers("/alumnos/**").hasAnyRole("ADMIN", "DOCENTE")

              .anyRequest().authenticated()
          )
          .formLogin(form -> form
              .usernameParameter("email") // cambia la palabra username por email para que spring se encargue automaticamente
              .loginPage("/login")    //template de login
              .permitAll()
              //.defaultSuccessUrl("/", true) // redirigir tras login exitoso TODO: ver a donde redirigir una vez que inicie sesion
              .successHandler(customAuthenticationSuccessHandler)
          )
          .oauth2Login(oauth2 -> oauth2
              .loginPage("/login")
              .authorizationEndpoint(endpoint -> endpoint
                  .baseUri("/oauth2/authorization")
              )
             .successHandler(customAuthenticationSuccessHandler)
          )
          .logout(logout -> logout
              .logoutUrl("/logout")
              .logoutSuccessUrl("/login?logout") // redirigir tras logout
              .permitAll()
          )
          .exceptionHandling(ex -> ex
              // Usuario no autenticado → redirigir a login
              .authenticationEntryPoint((request, response, authException) ->
                  response.sendRedirect("/login?unauthorized")
              )
              // Usuario autenticado pero sin permisos → redirigir a página de error
              .accessDeniedHandler((request, response, accessDeniedException) ->
                  response.sendRedirect("/403") //TODO: crear template de 403 y agregarla en HomeController
              )
          );

      return http.build();
    }
  }


