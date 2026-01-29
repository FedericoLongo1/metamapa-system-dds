package ar.edu.utn.frba.dds.fuenteproxyservice.services.external;

import ar.edu.utn.frba.dds.fuenteproxyservice.models.dtos.SolicitudEliminacionInputDTO;
import ar.edu.utn.frba.dds.fuenteproxyservice.models.dtos.external.metamap.MetamapColeccionDTO;
import ar.edu.utn.frba.dds.fuenteproxyservice.models.dtos.external.metamap.MetamapHechoDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
public class MetamapService {
    private WebClient webClient;
    public MetamapService(WebClient.Builder webClientBuilder, @Value("${api_metamap_base_url}") String baseUrl) {
        this.webClient = webClientBuilder.baseUrl(baseUrl).build();
    }
    public Mono<List<MetamapHechoDTO>> obtenerHechos() {
        return this.webClient
                .get()
                .uri("api/hechos")
                .retrieve()
                .bodyToFlux(MetamapHechoDTO.class)
                .collectList();
    }
    public Mono<List<MetamapColeccionDTO>> obtenerColecciones() {
        return this.webClient
                .get()
                .uri("api/colecciones")
                .retrieve()
                .bodyToFlux(MetamapColeccionDTO.class)
                .collectList();
    }
    public Mono<List<MetamapHechoDTO>> obtenerHechosDeColeccion(String handle) {
        return this.webClient
                .get()
                .uri("api/colecciones/"+handle+"/hechos")
                .retrieve()
                .bodyToFlux(MetamapHechoDTO.class)
                .collectList();
    }
    public void crearSolicitudEliminacion(SolicitudEliminacionInputDTO solicitudEliminacionInputDTO) {
         this.webClient
                .post()
                .uri("api/solicitudes/")
                .bodyValue(solicitudEliminacionInputDTO)
                .retrieve()
                .toBodilessEntity()
                .block();
    }
}
