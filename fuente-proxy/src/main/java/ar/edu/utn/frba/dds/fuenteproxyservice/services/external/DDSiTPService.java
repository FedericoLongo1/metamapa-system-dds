package ar.edu.utn.frba.dds.fuenteproxyservice.services.external;

import ar.edu.utn.frba.dds.fuenteproxyservice.models.dtos.external.desastres.DDSiTPHechoDTO;
import ar.edu.utn.frba.dds.fuenteproxyservice.models.dtos.external.desastres.DDSiTPServiceResponseDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
public class DDSiTPService {
    private WebClient webClient;
    private String accessToken;
    public DDSiTPService(
            WebClient.Builder webClientBuilder,
            @Value("${api_ddsi_tp_api_key}") String apiKey,
            @Value("${api_ddsi_tp_base_url}") String baseUrl) {
        this.webClient = webClientBuilder.baseUrl(baseUrl).build();
        this.accessToken = apiKey;
    }

    public Mono<List<DDSiTPHechoDTO>> getAllHechos() {
        return this.obtenerResponseDTO("/api/desastres?page=1&per_page=100")
                .flatMap(response -> Flux.range(1, response.getLast_page())
                        .flatMap(page -> this.obtenerResponseDTO("/api/desastres?page="+page+"&per_page=100")
                                .map(DDSiTPServiceResponseDTO::getData)
                                .flatMapMany(Flux::fromIterable),10
                        )
                        .collectList());
    }
    private Mono<DDSiTPServiceResponseDTO> obtenerResponseDTO(String url){
        return webClient.get()
                .uri(url)
                .headers(h -> h.setBearerAuth(this.accessToken))
                .retrieve()
                .bodyToMono(DDSiTPServiceResponseDTO.class);
    }

}