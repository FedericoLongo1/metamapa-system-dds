package ar.edu.utn.frba.dds.generadordepantallas.controllers;

import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.ColeccionDTO;
import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.auth.Rol;
import ar.edu.utn.frba.dds.generadordepantallas.services.AgregadorService;
import ar.edu.utn.frba.dds.generadordepantallas.services.ColeccionService;
import ar.edu.utn.frba.dds.generadordepantallas.services.DinamicaService;

import jakarta.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Objects;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.*;
import ar.edu.utn.frba.dds.generadordepantallas.models.dto.output.ColeccionOutputDTO;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ColeccionController {
  private ColeccionService coleccionService;
  private final AgregadorService agregadorService;
  private final DinamicaService dinamicaService;

  @Autowired
  private ObjectMapper objectMapper;
  public ColeccionController(AgregadorService agregadorService, ColeccionService coleccionService, DinamicaService dinamicaService) {
    this.agregadorService = agregadorService;
    this.coleccionService = coleccionService;
    this.dinamicaService = dinamicaService;
  }

  @GetMapping("/coleccion")
  public String misColecciones(@RequestParam(required = false, defaultValue = "0") int page, @RequestParam(required = false, defaultValue = "6") int size, Model model, HttpSession session) {
    PaginaDTO<ColeccionDTO> paginaColecciones = coleccionService.obtenerColecciones(page, size);
    List<ColeccionDTO> colecciones = paginaColecciones.getContent();
    this.verificarAuth(model, session);
    model.addAttribute("agregador", agregadorService.getBaseUrl());
    model.addAttribute("titulo", "Colecciones");
    model.addAttribute("colecciones", colecciones);
    model.addAttribute("pagina", paginaColecciones);
    return "colecciones/colecciones";
  }

  // POST - Filtrar hechos (acepta handle en la URL también)
  @PostMapping(value = {"coleccion/filtrar", "coleccion/{handle}"})
  public String filtrarHechos(@PathVariable(required = false) String handle,
                              RequestFiltrosDTO requestFiltrosDTO,
                              Model model, HttpSession session) {

    // Usar handle de la URL si existe, sino del DTO
    if (handle == null) {
      handle = requestFiltrosDTO.getHandle();
    }

    ColeccionDTO coleccion = this.agregadorService.obtenerColeccion(handle);

    // Obtener hechos filtrados
    List<HechoDTO> hechos = agregadorService.filtrarHechos(requestFiltrosDTO);

    // Procesar coordenadas
    //procesarCoordenadas(hechos);

    // Agregar atributos al modelo
    this.verificarAuth(model, session);
    model.addAttribute("handle", handle);
    model.addAttribute("requestFiltros", requestFiltrosDTO); // IMPORTANTE: mantener los filtros aplicados
    model.addAttribute("agregador", agregadorService.getBaseUrl());
    model.addAttribute("titulo", coleccion != null ? coleccion.getTitulo() : "");
    model.addAttribute("descripcion", coleccion != null ? coleccion.getDescripcion() : "");
    model.addAttribute("hechos", hechos);
    model.addAttribute("fuentes", coleccion != null ? coleccion.getFuentes() : new ArrayList<>());
    model.addAttribute("criterios", coleccion != null ? coleccion.getCriterios() : new ArrayList<>());
    model.addAttribute("categorias", Objects.requireNonNull(this.dinamicaService.obtenerCategorias().block()).stream().map(CategoriaDTO::getNombre).toList());
    model.addAttribute("filtroActivo", true);

    // Renderizar la misma vista que el GET
    return "colecciones/hechosColeccion";
  }

  // GET - Mostrar colección (sin filtros)
  @GetMapping("coleccion/{handle}")
  public String hechosColeccion(@PathVariable String handle, Model model, HttpSession session) {

    ColeccionDTO coleccion = this.agregadorService.obtenerColeccion(handle);

    // Obtener todos los hechos de la colección
    List<HechoDTO> hechos = coleccion != null && coleccion.getHechos() != null
        ? coleccion.getHechos()
        : new ArrayList<>();

    // Procesar coordenadas

    // Agregar atributos al modelo
    model.addAttribute("handle", handle);
    model.addAttribute("requestFiltros", new RequestFiltrosDTO()); // Objeto vacío para evitar errores
    model.addAttribute("agregador", agregadorService.getBaseUrl());
    model.addAttribute("titulo", coleccion != null ? coleccion.getTitulo() : "");
    model.addAttribute("descripcion", coleccion != null ? coleccion.getDescripcion() : "");
    model.addAttribute("hechos", hechos);
    model.addAttribute("fuentes", coleccion != null ? coleccion.getFuentes() : new ArrayList<>());
    model.addAttribute("criterios", coleccion != null ? coleccion.getCriterios() : new ArrayList<>());
    model.addAttribute("categorias", Objects.requireNonNull(this.dinamicaService.obtenerCategorias().block()).stream().map(CategoriaDTO::getNombre).toList());
    model.addAttribute("filtroActivo", false);
    this.verificarAuth(model, session);

    return "colecciones/hechosColeccion";
  }


/*
  // Método auxiliar para procesar coordenadas
  private void procesarCoordenadas(List<HechoDTO> hechos) {
    if (hechos == null) return;

    for (HechoDTO hecho : hechos) {
      if (hecho != null && hecho.getLugarDelAcontecimiento() != null) {
        String lugar = hecho.getLugarDelAcontecimiento();
        if (!lugar.isBlank()) {
          String[] partes = lugar.split(",");
          if (partes.length == 2) {
            try {
              hecho.setLongitud(Double.parseDouble(partes[1].trim()));
              hecho.setLatitud(Double.parseDouble(partes[0].trim()));
            } catch (NumberFormatException e) {
              System.err.println("Error parsing coordenadas para hecho " + hecho.getId());
            }
          }
        }
      }
    }
  }

 */

  @GetMapping("/crearColeccion")
  public String crearColeccion(Model model, HttpSession session) throws Exception {
    List<FuenteDTO> fuentes = coleccionService.obtenerTodosLasFuentes();

    List<CriterioTemplateDTO> criterios = coleccionService.obtenerTodosLosCriterios();

    model.addAttribute("titulo", "Crear Coleccion ");
    model.addAttribute("fuentes", fuentes);

    model.addAttribute("criterios", criterios);

    String criteriosJson = objectMapper.writeValueAsString(criterios);
    model.addAttribute("criteriosJson", criteriosJson);

    // ATENCIÓN: El 'action' ya no lo usaremos, el JS se encarga
    model.addAttribute("action", "/coleccion");
    this.verificarAuth(model, session);
    return "colecciones/crearColeccion";
  }


  @GetMapping("/editarColeccion/{handle}")
  public String mostrarFormularioEdicion(@PathVariable String handle, Model model, HttpSession session) {
    try{
      // 1. Busca la colección (que ahora tiene la data de criterios pre-cargada)
      ColeccionOutputDTO coleccion = coleccionService.buscarPorHandle(handle);

      // 2. Busca las plantillas (para el dropdown)
      List<CriterioTemplateDTO> criteriosTemplates = coleccionService.obtenerTodosLosCriterios();
      List<CategoriaDTO> categorias = dinamicaService.obtenerCategorias().block();

      model.addAttribute("categorias", categorias);
      model.addAttribute("coleccion", coleccion); // DTO con data pre-cargada
      model.addAttribute("fuentes", coleccionService.obtenerTodosLasFuentes());
      model.addAttribute("criterios", criteriosTemplates); // Plantillas para el dropdown

      // 3. Pasamos data CRÍTICA al JS:
      //    a) Todas las plantillas de criterios (para saber qué inputs crear)
      model.addAttribute("criteriosJson", objectMapper.writeValueAsString(criteriosTemplates));
      //    b) La configuración ACTUAL de la colección (para pre-rellenar)
      model.addAttribute("coleccionCriteriosJson", objectMapper.writeValueAsString(coleccion.getCriteriosDePertenencia()));
      this.verificarAuth(model, session);

      return "colecciones/modificarColeccion";

    } catch (Exception e) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Colección no encontrada");
    }
  }

  // 👇 CAMBIO 4: El POST (usando la estrategia del input oculto)
  @PostMapping("/editarColeccion/{handle}")
  public String enviarEdicionColeccion(@PathVariable String handle,
                                       @RequestParam("payload") String payloadJson, // <-- Recibe el JSON
                                       RedirectAttributes redirectAttributes) {
    try {
      ColeccionInputDTO coleccionInput = objectMapper.readValue(payloadJson, ColeccionInputDTO.class);

      ColeccionOutputDTO coleccionActualizada = coleccionService.editarColeccion(handle, coleccionInput);

      redirectAttributes.addFlashAttribute("mensaje", "Cambios aplicados con éxito");
      redirectAttributes.addFlashAttribute("idColeccion", coleccionActualizada.getHandle());

      return "redirect:/editarColeccion/" + handle;
    } catch (Exception e) {
      redirectAttributes.addFlashAttribute("error", "Error al actualizar la colección");
      return "redirect:/editarColeccion/" + handle;
    }
  }


  @PostMapping("/coleccion")
  public String guardarColeccion(
          @RequestParam("payload") String payloadJson,
          RedirectAttributes redirectAttributes) {

    try {
      // 5. Convierte manualmente el string JSON al DTO
      ColeccionInputDTO coleccionInput = objectMapper.readValue(payloadJson, ColeccionInputDTO.class);

      // 6. Llama al servicio (que ya espera el DTO)
      ColeccionOutputDTO coleccionCreada = coleccionService.subirColeccion(coleccionInput);

      // 7. ¡Ahora sí funcionan los atributos flash!
      redirectAttributes.addFlashAttribute("mensaje", "Colección creada con éxito");
      redirectAttributes.addFlashAttribute("idColeccion", coleccionCreada.getHandle());

    } catch (Exception e) {
      redirectAttributes.addFlashAttribute("error", "Error al crear la colección");
    }

    // 8. Devuelve el redirect que Thymeleaf SÍ entiende
    return "redirect:/crearColeccion";
  }



  @GetMapping("/coleccionesSugeridas")
  public String coleccionesSugeridas(Model model, HttpSession session,
                                     @RequestParam(value = "q", required = false) String q) {
    List<ColeccionDTO> colecciones = coleccionService.buscarSugeridas(q, 8);
    model.addAttribute("titulo", "Colecciones sugeridas");
    model.addAttribute("q", q == null ? "" : q.trim());
    model.addAttribute("colecciones", colecciones);
    System.out.println("=================EN EL CONTROLLER DE COLECCIONES DEL GENERADOR===============");
    System.out.println(q);
    System.out.println(colecciones);
    this.verificarAuth(model, session);
    return "colecciones/recomendadas";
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
