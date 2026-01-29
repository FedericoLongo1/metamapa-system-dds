package ar.edu.utn.frba.dds.estadisticas.models.endpoints.impl;

import ar.edu.utn.frba.dds.estadisticas.models.Informe;
import ar.edu.utn.frba.dds.estadisticas.models.dto.input.EstadisticasEliminacionDTO;
import ar.edu.utn.frba.dds.estadisticas.models.dto.input.HechosEstadisticasDTO;
import ar.edu.utn.frba.dds.estadisticas.models.endpoints.IEndpointCantidad;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.reactive.function.client.WebClient;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class EndpointCantidad implements IEndpointCantidad {

  @Override
  public void registrarEnInforme(Informe informe,
                                 List<HechosEstadisticasDTO> hechos,
                                 List<EstadisticasEliminacionDTO> solicitudes) {
    if (solicitudes == null || solicitudes.isEmpty()) {
      informe.registrarCantidadDeSolicitudesSpam(0);
      return;
    }

    long spam = solicitudes.stream()
            .filter(s -> s.getEstadoActualId() != null && s.getEstadoActualId() == -1L)
            .count();

    // El Informe espera Integer
    informe.registrarCantidadDeSolicitudesSpam(Math.toIntExact(spam));
  }
}
