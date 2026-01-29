package ar.edu.utn.frba.dds.generadordepantallas.controllers;

import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.RequestEstadoDTO;
import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.RequestSolicitudDeEliminacionDTO;
import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.auth.Rol;
import ar.edu.utn.frba.dds.generadordepantallas.services.ManejoDeHechosService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Controller
public class PostController {

  private final ManejoDeHechosService manejoDeHechosService;

  PostController(ManejoDeHechosService manejoDeHechosService){
    this.manejoDeHechosService = manejoDeHechosService;
  }


  @PostMapping(path = "/manejarSolicitud", consumes = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<Void> manejarSolicitud(@RequestBody RequestEstadoDTO request, HttpSession session) {
    ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
    HttpServletRequest sesion = attributes.getRequest();

    request.setIdAdmin((Long) sesion.getSession().getAttribute("id"));

    manejoDeHechosService.manejarSolicitudDeModificacion(request);
    return ResponseEntity.ok().build();
  }

  @PostMapping(path = "/manejarRevision", consumes = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<Void> manejarRevision(@RequestBody RequestEstadoDTO request) {
    manejoDeHechosService.manejarRevision(request);
    return ResponseEntity.ok().build();
  }

  @PostMapping(path = "/solicitarEliminacion", consumes = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<Void> solicitarEliminar(@RequestBody RequestSolicitudDeEliminacionDTO request) {
    manejoDeHechosService.crearSolicitudDeEliminacion(request);
    return ResponseEntity.ok().build();
  }

}

