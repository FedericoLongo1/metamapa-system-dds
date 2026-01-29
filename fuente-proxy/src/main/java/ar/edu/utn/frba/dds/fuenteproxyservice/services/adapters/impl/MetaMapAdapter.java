package ar.edu.utn.frba.dds.fuenteproxyservice.services.adapters.impl;

import ar.edu.utn.frba.dds.fuenteproxyservice.models.dtos.*;

import ar.edu.utn.frba.dds.fuenteproxyservice.services.adapters.IAdapterExternalService;
import ar.edu.utn.frba.dds.fuenteproxyservice.services.external.MetamapService;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
public class MetaMapAdapter implements IAdapterExternalService {
    private MetamapService metamapService;

    public MetaMapAdapter(MetamapService metamapService) {
        this.metamapService = metamapService;
    }
    @Override
    public Mono<List<HechoOutputDTO>> buscarHechos() {
        return this.metamapService.obtenerHechos()
                .map(lista -> lista.stream()
                        .map(hecho -> {
                            HechoOutputDTO hechoOutputDTO = HechoOutputDTO.metamapHechoToOutputDTO(hecho);
                            hechoOutputDTO.setFuenteExterna(this.metamapService.getClass().getSimpleName());
                            return hechoOutputDTO;
                        })
                        .toList());
    }

    public Mono<List<ColeccionOutputDTO>> buscarColecciones() {
        return this.metamapService.obtenerColecciones()
                .map(lista -> lista.stream()
                        .map(ColeccionOutputDTO::metamapColeccionDTO)
                        .toList());
    }
    public Mono<List<HechoOutputDTO>> buscarHechosDeColeccion(ColeccionInputDTO coleccionInputDTO) {
        String coleccionHandle = coleccionInputDTO.getHandle();

        return this.metamapService.obtenerHechosDeColeccion(coleccionHandle)
                .map(lista -> lista.stream()
                        .map(HechoOutputDTO::metamapHechoToOutputDTO)
                        .toList());
    }
    @Override
    public void solicitarEliminacionHecho(SolicitudEliminacionInputDTO solicitudEliminacionInputDTO) {
        this.metamapService
                .crearSolicitudEliminacion(solicitudEliminacionInputDTO);
    }

    @Override
    public Boolean buscarAdapter(String fuenteExterna) {
        return fuenteExterna.equals(this.metamapService.getClass().getSimpleName());
    }
}
