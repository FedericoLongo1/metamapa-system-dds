package ar.edu.utn.frba.dds.fuenteproxyservice.services.impl;

import ar.edu.utn.frba.dds.fuenteproxyservice.models.dtos.HechoOutputDTO;
import ar.edu.utn.frba.dds.fuenteproxyservice.models.dtos.SolicitudEliminacionInputDTO;
import ar.edu.utn.frba.dds.fuenteproxyservice.models.entities.SolicitudEliminacion;
import ar.edu.utn.frba.dds.fuenteproxyservice.models.exceptions.NoEncontradoAdapterFuenteExterna;
import ar.edu.utn.frba.dds.fuenteproxyservice.models.repositorios.ISolicitudEliminacionRepositorio;
import ar.edu.utn.frba.dds.fuenteproxyservice.services.IHechosService;
import ar.edu.utn.frba.dds.fuenteproxyservice.services.adapters.IAdapterExternalService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class HechosService implements IHechosService {
    private List<IAdapterExternalService> adapterHechoServices;
    private Integer horasDesdeActualizacion;
    private ISolicitudEliminacionRepositorio solicitudEliminacionRepositorio;

    public HechosService(List<IAdapterExternalService> adapterHechoServices,@Value("${time.since.update}") String timeSinceUpdate,ISolicitudEliminacionRepositorio solicitudEliminacionRepositorio) {
        this.adapterHechoServices = adapterHechoServices;
        this.horasDesdeActualizacion = Integer.parseInt(timeSinceUpdate);
        this.solicitudEliminacionRepositorio = solicitudEliminacionRepositorio;
    }
    @Override
    public Mono<List<HechoOutputDTO>> buscarHechos() {
        List<SolicitudEliminacion> eliminaciones = solicitudEliminacionRepositorio.findAll();
        return Flux.fromIterable(adapterHechoServices)
                .flatMap(adapter -> adapter.buscarHechos())
                .flatMap(list -> Flux.fromIterable(list))
                //Se filtra los hechos eliminados, util si el servicio externo sigue enviando el hecho eliminado
                .filter(hecho -> eliminaciones.stream()
                        .noneMatch(s ->
                                        s.getIdHecho().equals(hecho.getId()) &&
                                                s.getFuenteExterna().equals(hecho.getFuenteExterna())
                                  )
                       )
                .collectList();
    }
    @Override
    public Mono<List<HechoOutputDTO>> obtenerHechosActualizados(LocalDateTime fechaDePeticion) {
        return buscarHechos()
                .map(list -> list.stream()
                        .filter(hecho -> hecho.getFechaDeModificacion() == null || Duration.between(hecho.getFechaDeModificacion(), fechaDePeticion).toHours() < horasDesdeActualizacion )
                        .toList()
                );
    }

    @Override
    public void solicitarEliminacionHecho(SolicitudEliminacionInputDTO solicitud) {
        this.adapterHechoServices.stream()
                .filter(a -> a.buscarAdapter(solicitud.getFuenteExterna()))
                .findFirst()
                .ifPresentOrElse(
                        adapter -> {
                            System.out.println("Realizando solicitud para la fuente externa: " + solicitud.getFuenteExterna());
                            solicitudEliminacionRepositorio.save(SolicitudEliminacion.of(solicitud));
                            adapter.solicitarEliminacionHecho(solicitud);
                        },
                        () -> {
                            throw new NoEncontradoAdapterFuenteExterna(
                                    "No se encontró un adapter para la fuente: " + solicitud.getFuenteExterna()
                            );
                        }
                        );
    }

}
