package ar.edu.utn.frba.dds.estadisticas.models.endpoints;

import ar.edu.utn.frba.dds.estadisticas.models.Informe;
import ar.edu.utn.frba.dds.estadisticas.models.dto.input.EstadisticasEliminacionDTO;
import ar.edu.utn.frba.dds.estadisticas.models.dto.input.HechosEstadisticasDTO;
import org.springframework.web.reactive.function.client.WebClient;
import java.util.List;

public interface IEndpointCantidad extends IEndpoint{

  void registrarEnInforme(Informe informe,
                                 List<HechosEstadisticasDTO> hechos,
                                 List<EstadisticasEliminacionDTO> solicitudes);
}
