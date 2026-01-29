package ar.edu.utn.frba.dds.generadordepantallas.controllers;

import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.CategoriaDTO;
import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.FuenteDTO;
import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.HechoDTO;
import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.PaginaDTO;
import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.auth.Rol;
import ar.edu.utn.frba.dds.generadordepantallas.services.AgregadorService;
import ar.edu.utn.frba.dds.generadordepantallas.services.DinamicaService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.HechoInputDTO;
import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.HechoOutputDTO;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;
import java.nio.file.Paths;


@Controller
public class HechosController {
  private DinamicaService dinamicaService;
  private final AgregadorService agregadorService;

  public HechosController(AgregadorService agregadorService, DinamicaService dinamicaService) {
    this.agregadorService = agregadorService;
    this.dinamicaService = dinamicaService;
  }

  @GetMapping("/subirHecho")
  public String subirHecho(Model model, HttpSession session){
    List<CategoriaDTO> categorias = dinamicaService.obtenerCategorias().block();
    model.addAttribute("titulo", "Compartir Hecho");
    model.addAttribute("categorias", categorias);
    model.addAttribute("action", "/hechos");
    this.verificarAuth(model, session);

    return "hechos/creacionHecho";
  }

  @GetMapping("/subirHechosCSV")
  public String subirHechoCSV(Model model){
    List<FuenteDTO> fuentes = agregadorService.obtenerFuentesEstaticas();
    model.addAttribute("titulo", "Importar Hecho");
    model.addAttribute("fuentes", fuentes);
    model.addAttribute("action", "/subirHechosCSV");
    model.addAttribute("icono", true);

    return "hechos/importarCSV";
  }

  @PostMapping("/subirHechosCSV")
  public String subirHechoCSVAFuenteEstatica(@RequestParam("file") MultipartFile file, @RequestParam("id") Long id, RedirectAttributes redirectAttributes){
    try {
      ResponseEntity<?> respuesta = agregadorService.importarCSVFuenteEstatica(file, id);

      if (respuesta.getStatusCode().is2xxSuccessful()) {
        redirectAttributes.addFlashAttribute("mensaje", "El archivo se importó correctamente.");

      } else {
        String errorMsg = (String) respuesta.getBody();
        redirectAttributes.addFlashAttribute("error", "Error al importar: " + errorMsg);
      }

    } catch (Exception e) {
      redirectAttributes.addFlashAttribute("error", "Ocurrió un error inesperado en el servidor.");
    }

    return "redirect:/subirHechosCSV";

  }

  @PostMapping("/hechos")
  public String enviarHecho(@ModelAttribute HechoInputDTO hechoDTO,
                            @RequestParam(value = "multimedia", required = false) List<MultipartFile> archivos,
                            RedirectAttributes redirectAttributes) {
    try {
      ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
      jakarta.servlet.http.HttpServletRequest request = attributes.getRequest();
      Long id_contribuyente = (Long) request.getSession().getAttribute("id");

      hechoDTO.setId_usuario(id_contribuyente);

      HechoOutputDTO hecho = dinamicaService.subirHecho(hechoDTO, archivos); // suponiendo que devuelve el Hecho creado

      redirectAttributes.addFlashAttribute("mensaje", "Hecho enviado con éxito");
      redirectAttributes.addFlashAttribute("idHecho", hecho.getId());

    }catch (Exception e){
      redirectAttributes.addFlashAttribute("error", "Error al enviar el hecho. Por favor, intente de nuevo.");
      System.out.println(e.getMessage());
    }
    return "redirect:/subirHecho";
  }

  @GetMapping("/misHechos")
  public String misHechos(@RequestParam (required = false, defaultValue = "0") int page, @RequestParam (required = false, defaultValue = "6") int size, Model model){

    ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
    jakarta.servlet.http.HttpServletRequest request = attributes.getRequest();
    Long id_contribuyente = (Long) request.getSession().getAttribute("id");

    PaginaDTO<HechoDTO> paginaHechos = dinamicaService.obtenerHechosContribuyente(id_contribuyente, page, size);
    List<HechoDTO> hechos = paginaHechos.getContent();
    model.addAttribute("hechos", hechos);
    model.addAttribute("pagina", paginaHechos);
    model.addAttribute("idContribuyente", id_contribuyente);
    model.addAttribute("dinamica", dinamicaService.getBaseUrl());
    model.addAttribute("icono", true);

    return "hechos/misHechos";
  }


  @GetMapping("/hechos/{id}")
  public String visualizarHecho(@PathVariable Long id, Model model, HttpSession session){

    Optional<HechoDTO> hechoOpt = agregadorService.obtenerHechoPorId(id);

    if (hechoOpt.isPresent()) {
      this.verificarAuth(model, session);
      HechoDTO hecho = hechoOpt.get();
      model.addAttribute("id", id);
      model.addAttribute("titulo", hecho.getTitulo());
      model.addAttribute("descripcion", hecho.getDescripcion());
      model.addAttribute("categoria", hecho.getCategoria());
      model.addAttribute("fecha", hecho.getFechaDelAcontecimiento());
      model.addAttribute("ubicacion", hecho.getLugarDelAcontecimiento());
      List<String> nombreArchivos = hecho.getContenidoMultimedia().stream().map(Paths::get).map(path -> path.getFileName().toString()).toList();
      model.addAttribute("contenidoMultimedia", nombreArchivos);
      model.addAttribute("etiquetas", hecho.getEtiquetas());
      model.addAttribute("agregador", agregadorService.getBaseUrl());
    } else {
      return "redirect:/404";
    }

    return "hechos/visualizarHecho";
  }

  @GetMapping("/hechos/misHechos/{id}")
  public String visualizarHechoPropio(@PathVariable Long id, Model model){
    HechoDTO hecho;

    try {
      hecho = dinamicaService.obtenerHechoPorId(id);
      System.out.println(hecho.getEtiquetas());
    } catch (Exception ex){
      return "redirect:/404";
    }

    String estado = switch (hecho.getEstadoRevision()) {
      case "ACEPTADO" -> "Aceptado";
      case "RECHAZADO" -> "Rechazado";
      case "PENDIENTE" -> "Pendiente";
      case "ACEPTADO_CON_SUGERENCIA" -> "Aceptado con sugerencia";
      default -> "";
    };

    model.addAttribute("icono", true);
    model.addAttribute("id", id);
    model.addAttribute("titulo", hecho.getTitulo());
    model.addAttribute("descripcion", hecho.getDescripcion());
    model.addAttribute("categoria", hecho.getCategoria());
    model.addAttribute("fecha", hecho.getFechaDelAcontecimiento());
    model.addAttribute("ubicacion", hecho.getLatitud() + ", " + hecho.getLongitud());
    model.addAttribute("latitud", hecho.getLatitud() );
    model.addAttribute("longitud", hecho.getLongitud());

    List<String> nombreArchivos = hecho.getContenidoMultimedia().stream().map(Paths::get).map(path -> path.getFileName().toString()).toList();
    model.addAttribute("contenidoMultimedia", nombreArchivos);
    model.addAttribute("etiquetas", hecho.getEtiquetas());
    model.addAttribute("estado", estado);
    model.addAttribute("dinamica", this.dinamicaService.getBaseUrl());

    if (hecho.getSugerencias() != null) {
      model.addAttribute("sugerenciaTitulo", hecho.getSugerencias().getTitulo());
      model.addAttribute("sugerenciaDescripcion", hecho.getSugerencias().getDescripcion());
      model.addAttribute("sugerenciaCategoria", hecho.getSugerencias().getCategoria());
      model.addAttribute("sugerenciaUbicacion", hecho.getSugerencias().getUbicacion());
      model.addAttribute("sugerenciaFecha", hecho.getSugerencias().getFechaDelAcontecimiento());
      model.addAttribute("sugerenciaMultimedia", hecho.getSugerencias().getContenidoMultimedia());
    }

    return "hechos/visualizarHechoDinamica";
  }

  public void verificarAuth(Model model, HttpSession session){
    Rol rol = (Rol) session.getAttribute("rol");
    if (rol == null){
      model.addAttribute("icono", false);
    } else {
      model.addAttribute("icono", true);
    }
  }


}
