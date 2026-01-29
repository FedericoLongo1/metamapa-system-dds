package ar.edu.utn.frba.dds.estadisticas.models.endpoints;

import java.util.List;
import java.util.Map;
import ar.edu.utn.frba.dds.estadisticas.models.Informe;
import ar.edu.utn.frba.dds.estadisticas.models.dto.input.EstadisticasEliminacionDTO;
import ar.edu.utn.frba.dds.estadisticas.models.dto.input.HechosEstadisticasDTO;
import org.springframework.web.reactive.function.client.WebClient;

public interface IEndpointCategoria extends IEndpoint{

 void registrarEnInforme(Informe informe,
                                List<HechosEstadisticasDTO> hechos,
                                List<EstadisticasEliminacionDTO> solicitudes);
}
