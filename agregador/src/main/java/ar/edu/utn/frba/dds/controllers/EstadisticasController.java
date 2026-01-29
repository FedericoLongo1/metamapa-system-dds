package ar.edu.utn.frba.dds.controllers;

import ar.edu.utn.frba.dds.models.dto.output.EstadisticasEliminacionDTO;
import ar.edu.utn.frba.dds.models.dto.output.HechosEstadisticasDTO;
import ar.edu.utn.frba.dds.services.IEstadisticasService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
public class EstadisticasController {
  
  private final IEstadisticasService estadisticasService;

  public EstadisticasController(IEstadisticasService estadisticasService){
  this.estadisticasService = estadisticasService;
  }

  @GetMapping("estadisticas/hechos")
  public List<HechosEstadisticasDTO> hechosEstadisticas() { return estadisticasService.obtenerDatosEstadisticas(); }


  @GetMapping("estadisticas/solicitudes")
  public List<EstadisticasEliminacionDTO> solicitudesEstadisticas(){
    return estadisticasService.obtenerSolicitudesSpam();
  }
}
