package ar.edu.utn.frba.dds.fuenteproxyservice.services.adapters.impl;

import ar.edu.utn.frba.dds.fuenteproxyservice.models.dtos.HechoOutputDTO;
import ar.edu.utn.frba.dds.fuenteproxyservice.models.dtos.SolicitudEliminacionInputDTO;
import ar.edu.utn.frba.dds.fuenteproxyservice.models.dtos.external.desastres.DDSiTPHechoDTO;
import ar.edu.utn.frba.dds.fuenteproxyservice.services.adapters.IAdapterExternalService;
import ar.edu.utn.frba.dds.fuenteproxyservice.services.external.DDSiTPService;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
public class DDSiTPAdapter implements IAdapterExternalService {
    private DDSiTPService ddSiTPService;
    public DDSiTPAdapter(DDSiTPService ddSiTPService) {
        this.ddSiTPService = ddSiTPService;
    }
    @Override
    public Mono<List<HechoOutputDTO>> buscarHechos() {
        return ddSiTPService.getAllHechos()
                .defaultIfEmpty(List.of())
                .map(hechos ->hechos.stream()
                        .map(hecho ->{
                            HechoOutputDTO hechoOutputDTO = HechoOutputDTO.ddsiTPHechoToOutputDTO(hecho);
                            hechoOutputDTO.setFuenteExterna(this.ddSiTPService.getClass().getSimpleName());
                            return hechoOutputDTO;
                        })
                        .toList());
    }

    @Override
    public void solicitarEliminacionHecho(SolicitudEliminacionInputDTO solicitud) {

    }

    @Override
    public Boolean buscarAdapter(String fuenteExterna) {
        return fuenteExterna.equals(this.ddSiTPService.getClass().getSimpleName());
    }

}
