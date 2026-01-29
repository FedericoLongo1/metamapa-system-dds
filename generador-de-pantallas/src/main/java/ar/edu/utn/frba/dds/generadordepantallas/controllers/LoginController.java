package ar.edu.utn.frba.dds.generadordepantallas.controllers;

import ar.edu.utn.frba.dds.generadordepantallas.exceptions.NoCoincideContrasenia;
import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.auth.CrearUsuarioDTO;
import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.auth.RegisterResponse;
import ar.edu.utn.frba.dds.generadordepantallas.services.GestionUsuarioService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class LoginController {
  @Autowired
  private AuthenticationManager authManager;

  private final GestionUsuarioService gestionUsuarioService;

  public LoginController(GestionUsuarioService gestionUsuarioService){
    this.gestionUsuarioService = gestionUsuarioService;
  }

  @GetMapping("/login")
  public String login(Model model, Authentication authentication){
    if (authentication != null && authentication.isAuthenticated()) {
      return "redirect:/";
    }

    model.addAttribute("titulo", "login");
    return "auth/login";
  }

  @GetMapping("/register")
  public String register(Model model, Authentication authentication){

    if (authentication != null && authentication.isAuthenticated()) {
      return "redirect:/";
    }

    model.addAttribute("titulo", "Registrate");
    model.addAttribute("nuevoUsuario", new CrearUsuarioDTO());
    return "auth/signUp";
  }

  @PostMapping("/register")
  public String registerUser(@ModelAttribute CrearUsuarioDTO nuevoUsuario, HttpServletRequest req, RedirectAttributes redirectAttributes){
    try {

      if (!nuevoUsuario.getContrasenia().equals(nuevoUsuario.getConfirmacionContrasenia())){
        throw new NoCoincideContrasenia("Las contraseñas ingresadas no coinciden. Intente nuevamente.");
      }
      //TODO: Intentar crear usuario, si sale bien redirigirlo a misHechos
     RegisterResponse response = gestionUsuarioService.register(nuevoUsuario);

     System.out.println(response.getMessage());

      // Autenticar usando tu CustomAuthProvider
      UsernamePasswordAuthenticationToken authToken =
          new UsernamePasswordAuthenticationToken(nuevoUsuario.getEmail(), nuevoUsuario.getContrasenia()); //TODO: revisar si la encriptacion de la contraseña esta influyendo en la autenticacion
      Authentication authentication = authManager.authenticate(authToken);

      System.out.println("Usuario autenticado");

      // Guardar en SecurityContext y crear sesión SSR
      SecurityContextHolder.getContext().setAuthentication(authentication);
      req.getSession(true); // asegura la cookie de sesión

      return "redirect:/coleccion";
      //TODO: redirigir a otra vista

    } catch(Exception e){
      //TODO: si sale mal cargar denuevo signUp mostrando el error obtenido
   //  model.addAttribute("titulo", "Registrate");
     redirectAttributes.addFlashAttribute("error", e.getMessage());

      return "redirect:/register?error";
    }

  }
}
