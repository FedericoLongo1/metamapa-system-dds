package ar.edu.utn.frba.dds.estadisticas.models;

import ar.edu.utn.frba.dds.estadisticas.models.dto.input.EstadisticasEliminacionDTO;
import ar.edu.utn.frba.dds.estadisticas.models.dto.input.HechosEstadisticasDTO;
import ar.edu.utn.frba.dds.estadisticas.models.endpoints.IEndpoint;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

public class GeneradorDeInforme {
  private final List<IEndpoint> endpoints;

  public GeneradorDeInforme(List<IEndpoint> endpoints) {
    this.endpoints = endpoints;
  }

  public Informe solicitarMetricasTotales(List<HechosEstadisticasDTO> hechos,
                                          List<EstadisticasEliminacionDTO> solicitudes) {
    Informe informe = new Informe();
    for (IEndpoint ep : endpoints) {
      ep.registrarEnInforme(informe, hechos, solicitudes);
    }
    return informe;
  }

}
