package ar.edu.utn.frba.dds.fuenteproxyservice.services;

import ar.edu.utn.frba.dds.fuenteproxyservice.models.dtos.HechoOutputDTO;
import ar.edu.utn.frba.dds.fuenteproxyservice.models.dtos.SolicitudEliminacionInputDTO;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;

public interface IHechosService {
    Mono<List<HechoOutputDTO>> buscarHechos();
    Mono<List<HechoOutputDTO>> obtenerHechosActualizados(LocalDateTime fechaDePeticion);
    void solicitarEliminacionHecho(SolicitudEliminacionInputDTO solicitud);
}
