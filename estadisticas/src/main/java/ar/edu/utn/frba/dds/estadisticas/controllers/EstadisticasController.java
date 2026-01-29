package ar.edu.utn.frba.dds.estadisticas.controllers;

import ar.edu.utn.frba.dds.estadisticas.models.dto.output.CategoriaTopDTO;
import ar.edu.utn.frba.dds.estadisticas.models.dto.output.HoraTopPorCategoriaDTO;
import ar.edu.utn.frba.dds.estadisticas.models.dto.output.ProvinciaTopDeColeccionDTO;
import ar.edu.utn.frba.dds.estadisticas.models.dto.output.ProvinciaTopPorCategoriaDTO;
import ar.edu.utn.frba.dds.estadisticas.models.dto.output.SolicitudesSpamResumenDTO;
import ar.edu.utn.frba.dds.estadisticas.services.EstadisticasService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import java.util.Map;

@RestController
public class EstadisticasController {
  private final EstadisticasService estadisticasService;

  public EstadisticasController(EstadisticasService estadisticasService){
    this.estadisticasService = estadisticasService;
  }

  @GetMapping("/provincia/coleccion")
  public List<ProvinciaTopDeColeccionDTO> provinciaTopPorColeccion() {
    return this.estadisticasService.provinciaTopPorColeccion();
  }

  @GetMapping(value = "/categoria/top",produces = MediaType.APPLICATION_JSON_VALUE)
  public CategoriaTopDTO categoriaTop() {
    return this.estadisticasService.categoriaTop();
  }

  @GetMapping("/categoria/horaDelDia")
  public List<HoraTopPorCategoriaDTO> horaTopPorCategoria() {
    return this.estadisticasService.horaTopPorCategoria();
  }

  @GetMapping("/provincia/categoria")
  public List<ProvinciaTopPorCategoriaDTO> provinciaTopPorCategoria() {
    return this.estadisticasService.provinciaTopPorCategoria();
  }

  @GetMapping(value = "/cantidadDeSpam",produces = MediaType.APPLICATION_JSON_VALUE)
  public SolicitudesSpamResumenDTO cantidadDeSpam() {
    return this.estadisticasService.solicitudesSpamResumen();
  }

  @GetMapping("/informeEstadisticas")
  public ResponseEntity<byte[]> descargarEstadisticas(){
    byte[] zipData = this.estadisticasService.descargarInformeDeEstadisticas();

    return ResponseEntity.ok()
        .contentType(MediaType.APPLICATION_OCTET_STREAM)
        .header("Content-Disposition", "attachment; filename=estadisticas.zip")
        .body(zipData);
  }

}
