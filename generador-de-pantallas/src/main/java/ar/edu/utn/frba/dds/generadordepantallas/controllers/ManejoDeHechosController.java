package ar.edu.utn.frba.dds.generadordepantallas.controllers;

import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.CategoriaDTO;
import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.HechoDTO;
import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.HechoModificado;
import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.RequestManejarSolicitudDTO;
import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.SolicitudDeEliminacionDTO;
import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.SolicitudDeModificacionDTO;
import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.auth.RequestSolicitudModificacionDTO;
import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.auth.Rol;
import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.auth.contenidoMultimediaDTO;
import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.modificacionesHechoDTO;
import ar.edu.utn.frba.dds.generadordepantallas.services.DinamicaService;
import ar.edu.utn.frba.dds.generadordepantallas.services.ManejoDeHechosService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


import java.util.List;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;
import org.w3c.dom.html.HTMLParagraphElement;


@Controller
public class ManejoDeHechosController {

  private final ManejoDeHechosService manejoDeHechosService;
  private final DinamicaService dinamicaService;


  public ManejoDeHechosController(ManejoDeHechosService manejoDeHechosService, DinamicaService dinamicaService) {
    this.manejoDeHechosService = manejoDeHechosService;
    this.dinamicaService = dinamicaService;
  }

  @GetMapping("/solicitarEliminacion/{idHecho}")
  public String solicitarEliminacion(Model model, HttpSession session, @PathVariable Long idHecho) { //pasar id de usuario?

    HechoDTO hecho = this.manejoDeHechosService.obtenerHechoPorId(idHecho);

    this.verificarAuth(model, session);

    model.addAttribute("titulo", "Solicitar Eliminación - MetaMapa");
    model.addAttribute("hecho", idHecho);
    model.addAttribute("titulo_hecho", hecho.getTitulo());
    model.addAttribute("descripcion", hecho.getDescripcion());
    model.addAttribute("categoria", hecho.getCategoria());
    model.addAttribute("fecha", hecho.getFechaDelAcontecimiento());
    model.addAttribute("ubicacion", hecho.getLugarDelAcontecimiento());

    return "controlDeHechos/solicitarEliminacion";
  }

  @GetMapping("/solicitudEliminacion/{id_solicitud}")
  public String eliminacionesPendientes(Model model, @PathVariable Long id_solicitud) { //pasar id de usuario (?

    SolicitudDeEliminacionDTO solicitud = this.manejoDeHechosService.obtenerEliminacionPorID(id_solicitud);
    HechoDTO hecho = solicitud.getHecho();

    model.addAttribute("icono", true);
    model.addAttribute("titulo", "Revisar Eliminacion - MetaMapa");
    model.addAttribute("titulo_hecho", hecho.getTitulo());
    model.addAttribute("descripcion", hecho.getDescripcion());
    model.addAttribute("categoria", hecho.getCategoria());
    model.addAttribute("fecha", hecho.getFechaDelAcontecimiento());
    model.addAttribute("id_hecho", hecho.getId());
    model.addAttribute("id_solicitud", id_solicitud);
    model.addAttribute("estado", solicitud.getEstado());
    model.addAttribute("ubicacion", hecho.getLugarDelAcontecimiento());
    model.addAttribute("motivo", solicitud.getMotivo());
    return "controlDeHechos/revisionHechoEliminacion";
  }

  //ver las solicitudes de eliminacion (? o los hechos cuando se suben por primera vez (?
  //@GetMapping("/hechosPendientes")
  @GetMapping("/manejo/hechos-pendientes") // <-- RUTA CAMBIADA
  public String hechosPendientes(Model model) { //pasar id de usuario (?
    List<HechoDTO> hechos = this.manejoDeHechosService.obtenerHechosPendientes();

    model.addAttribute("titulo", "Hechos Pendientes - MetaMapa");
    model.addAttribute("hechos", hechos);
    model.addAttribute("icono", true);

    //model.addAttribute("id_hecho", hecho.getId());


    return "controlDeHechos/hechosPendientesRevision";
  }

  @GetMapping("/revisionHecho/{idHecho}")
  public String revisionHecho(Model model, @PathVariable Long idHecho) { //pasar id de usuario (?

    HechoDTO hecho = this.manejoDeHechosService.obtenerHechoPorId(idHecho);

    model.addAttribute("dinamica", this.manejoDeHechosService.getBaseUrlDinamica());

    model.addAttribute("icono", true);
    model.addAttribute("idHecho", idHecho);
    model.addAttribute("titulo", "Revisar Hecho - MetaMapa");
    model.addAttribute("titulo_hecho", hecho.getTitulo());
    model.addAttribute("descripcion", hecho.getDescripcion());
    model.addAttribute("categoria", hecho.getCategoria());
    model.addAttribute("fecha", hecho.getFechaDelAcontecimiento());
    model.addAttribute("multimedia_hecho", hecho.getContenidoMultimedia());
    model.addAttribute("ubicacion", hecho.getLugarDelAcontecimiento());

    return "controlDeHechos/revisionHecho";
  }

  @GetMapping("/modificacionesPendientes")
  public String modificacionesPendientes(Model model) {
    List<SolicitudDeModificacionDTO> solicitudes = this.manejoDeHechosService.obtenerSolicitudesDeModificacionPendientes();

    model.addAttribute("titulo", "Modificaciones Pendientes");
    model.addAttribute("solicitudes", solicitudes);
    model.addAttribute("icono", true);


    return "controlDeHechos/solicitudesDeModificacion";
  }

  @GetMapping("/cambiosHecho/{idSolicitud}")
  public String cambiosPendientes(Model model, @PathVariable Long idSolicitud) { //pasar id de usuario (?
    SolicitudDeModificacionDTO solicitudDeMoadificacion = this.manejoDeHechosService.obtenerSolicitudDeModificacionPendiente(idSolicitud);
    HechoDTO hecho = solicitudDeMoadificacion.getHecho();
    HechoModificado hechoModificado = solicitudDeMoadificacion.getCambios();

    model.addAttribute("icono", true);

    model.addAttribute("agregador", this.manejoDeHechosService.getBaseUrlAgregador());
    model.addAttribute("dinamica", this.manejoDeHechosService.getBaseUrlDinamica());

    model.addAttribute("titulo", "Evaluar Cambios - MetaMapa");
    model.addAttribute("solicitudId", solicitudDeMoadificacion.getId());

    model.addAttribute("id_hecho", hecho.getId());
    model.addAttribute("titulo_hecho", hecho.getTitulo());
    model.addAttribute("descripcion", hecho.getDescripcion());
    model.addAttribute("categoria", hecho.getCategoria());
    model.addAttribute("fecha", hecho.getFechaDelAcontecimiento());
    model.addAttribute("ubicacion", hecho.getLatitud() + hecho.getLongitud());
    model.addAttribute("multimedia_hecho", hecho.getContenidoMultimedia());
    model.addAttribute("latitud", hecho.getLatitud());
    model.addAttribute("longitud", hecho.getLongitud());

    model.addAttribute("id_hecho_modificado", hechoModificado.getId());
    model.addAttribute("titulo_hechoModificado", hechoModificado.getTitulo());
    model.addAttribute("descripcion_hechoModificado", hechoModificado.getDescripcion());
    model.addAttribute("categoria_hechoModificado", hechoModificado.getCategoria());
    model.addAttribute("fecha_hechoModificado", hechoModificado.getFechaDelAcontecimiento());
    model.addAttribute("ubicacion_hechoModificado", hechoModificado.getLatitud() + hecho.getLongitud());
    model.addAttribute("multimedia_hechoModificado", hechoModificado.getContenidoMultimedia().stream().map(contenidoMultimediaDTO::getPath).toList());
    model.addAttribute("latitud_hechoModificado", hechoModificado.getLatitud());
    model.addAttribute("longitud_hechoModificado", hechoModificado.getLongitud());

    return "controlDeHechos/evaluando-modificacion";
  }


  @PostMapping("/solicitudEliminacion/{id}/modificar")
  public ResponseEntity<Void> modificar(@PathVariable Long id,
                                        @RequestBody RequestManejarSolicitudDTO DTO) {


    ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
    jakarta.servlet.http.HttpServletRequest request = attributes.getRequest();
    Long id_admin = (Long) request.getSession().getAttribute("id");

    DTO.setIdUsuario(id_admin);
    this.manejoDeHechosService.modificar(id, DTO);
    return ResponseEntity.ok().build();
  }


  @GetMapping("/eliminaciones")
  public String obtenerEliminaciones(Model model) {
    List<SolicitudDeEliminacionDTO> solicitudes = this.manejoDeHechosService.obtenerSolicitudesDeEliminacion();
    List<HechoDTO> hechos = solicitudes.stream().map(SolicitudDeEliminacionDTO::getHecho).toList();

    model.addAttribute("titulo", "Solicitudes de Eliminación");
    model.addAttribute("solicitudes", solicitudes);
    model.addAttribute("icono", true);

    return "controlDeHechos/solicitudesDeEliminacion";
  }


  @PostMapping(
      value = "/hechos/{id}/modificar",
      consumes = MediaType.MULTIPART_FORM_DATA_VALUE
  )
  public String crearSolicitudDeModificacion(
      @PathVariable Long id,
      @ModelAttribute modificacionesHechoDTO dto, // SOLO campos de texto, fechas, etc. SIN MultipartFile
      @RequestParam(value = "multimedia", required = false) List<MultipartFile> archivos // acá vienen los files
  ) {
    try {
      // DTO limpio que va por JSON al agregador
      RequestSolicitudModificacionDTO request =
          new RequestSolicitudModificacionDTO(id, dto);

      // Llama al servicio que arma el multipart para el agregador
      manejoDeHechosService.crearSolicitudDeModificaicon(request, archivos);

      return "redirect:/hechos/" + id;

    } catch (Exception e) {
      e.printStackTrace();
      return "error";
    }
  }


  @GetMapping("/solicitarModificacion/{id}")
  public String modificarHecho(Model model, @PathVariable Long id) {
    HechoDTO hecho = manejoDeHechosService.obtenerHechoPorId(id);

    System.out.println( "Hecho que traigo del back" + hecho);
    List<CategoriaDTO> categorias = dinamicaService.obtenerCategorias().block();

    String fechaFormateada = "";
    if (hecho.getFechaDelAcontecimiento() != null) {
      try {
        LocalDateTime fechaLocal = LocalDateTime.parse(hecho.getFechaDelAcontecimiento());
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
        fechaFormateada = formatter.format(fechaLocal);
      } catch (Exception e) {
        fechaFormateada = hecho.getFechaDelAcontecimiento();
      }
    }

    model.addAttribute("icono", true);
    model.addAttribute("fechaFormateada", fechaFormateada);
    model.addAttribute("titulo", "Modificar Hecho - MetaMapa");
    model.addAttribute("hecho", hecho);
    model.addAttribute("categorias", categorias);
    model.addAttribute("action", "/hechos/" + id + "/modificar");

    return "controlDeHechos/crearSolicitudModificacion";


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








