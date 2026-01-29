package ar.edu.utn.frba.dds.generadordepantallas.controllers;

import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.auth.Rol;
import ar.edu.utn.frba.dds.generadordepantallas.services.EstadisticasService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class HomeController {
    private EstadisticasService estadisticasService;

    public HomeController(EstadisticasService estadisticasService) {
        this.estadisticasService = estadisticasService;
    }

  @GetMapping("/")
  public String landing(Model model, HttpSession session){
    model.addAttribute("titulo", "MetaMapa");
    this.verificarAuth(model, session);
    model.addAttribute("image",session.getAttribute("image"));
    return "landing";
  }

  @RequestMapping("/404")
  public String notFound(Model model, HttpSession session){
    this.verificarAuth(model, session);
    model.addAttribute("titulo", "No hay nada aca"); //TODO: cambiar titulo y argegar flashAttributes
    return "404";
  }

  @RequestMapping("/403")
  public String forbidden(Model model, HttpSession session){
    this.verificarAuth(model, session);
    model.addAttribute("titulo", "Te falta aura"); //TODO: cambiar titulo y argegar flashAttributes
    return "403";
  }

  @GetMapping("/control")
  public String panelDeControl(Model model){
      model.addAttribute("icono", true);
      model.addAttribute("categoriaTop", this.estadisticasService.obtenerCategoriaTop());
      model.addAttribute("spamResumen", this.estadisticasService.obtenerSolicitudesSpamResumen());
      model.addAttribute("horasTop", this.estadisticasService.obtenerHoraTopPorCategoria());
      model.addAttribute("provinciaCategoriaTop", this.estadisticasService.obtenerProvinciaTopPorCategoria());
      model.addAttribute("provinciaColeccionTop", this.estadisticasService.obtenerProvinciaTopPorColeccion());
      model.addAttribute("titulo", "Panel de control");
    return "panel-control";
  }

  @GetMapping("/fuente")
  public String crearFuente(Model model){
      model.addAttribute("icono", true);
      model.addAttribute("titulo", "Agregar Fuente");
    return "crear-fuente";
  }

  public void verificarAuth(Model model, HttpSession session){
    Rol rol = (Rol) session.getAttribute("rol");
    if (rol == null){
      model.addAttribute("icono", false);
      model.addAttribute("botonesAuth", true);
    } else {
      model.addAttribute("icono", true);
    }
  }

}
