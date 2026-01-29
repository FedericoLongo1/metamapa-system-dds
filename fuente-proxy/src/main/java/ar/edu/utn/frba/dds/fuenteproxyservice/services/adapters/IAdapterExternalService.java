package ar.edu.utn.frba.dds.fuenteproxyservice.services.adapters;

import ar.edu.utn.frba.dds.fuenteproxyservice.models.dtos.HechoOutputDTO;
import ar.edu.utn.frba.dds.fuenteproxyservice.models.dtos.SolicitudEliminacionInputDTO;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IAdapterExternalService {
    Mono<List<HechoOutputDTO>> buscarHechos();
    void solicitarEliminacionHecho(SolicitudEliminacionInputDTO solicitud);
    Boolean buscarAdapter(String fuenteExterna);
}
