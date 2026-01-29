package ar.edu.utn.frba.dds.generadordepantallas.services;

import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.ColeccionDTO;
import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.FuenteDTO;
import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.HechoDTO;
import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.RequestFiltrosDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeoutException;

@Service
public class AgregadorService {
    private final String baseUrl;
    private final WebClient webClient;

    public AgregadorService(@Value("${url.agregador}") String baseUrl) {
        this.baseUrl = baseUrl;
        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .build();
    }


    public Optional<HechoDTO> obtenerHechoPorId(Long id) {
        try {
            HechoDTO hecho = webClient.get()
                    .uri("/public/hechos/{id}", id)
                    .retrieve()
                    .bodyToMono(HechoDTO.class)
                    .block(); // bloquea hasta recibir la respuesta

            return Optional.ofNullable(hecho);

        } catch (WebClientResponseException.NotFound ex) {
            return Optional.empty();
        } catch (Exception ex) {
            throw new RuntimeException("Error al consultar el hecho con ID " + id, ex);
        }
    }

    public ColeccionDTO obtenerColeccion(String handle) {
        try {
            ColeccionDTO coleccion = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/public/coleccion/{handle}")
                            .build(handle))
                    .retrieve()
                    .bodyToMono(ColeccionDTO.class)
                    .block();

            return coleccion;
        } catch (Exception ex) {
            System.out.println(ex);
            return new ColeccionDTO();
        }
    }

    public List<FuenteDTO> obtenerFuentesEstaticas(){
        return webClient.get()
            .uri("/admin/fuentes")
            .retrieve()
            .bodyToFlux(FuenteDTO.class)
            .collectList().block()
            .stream()
            .filter( dto -> dto.getTipoFuente().equals("ESTATICA"))
            .toList();
    }

    public ResponseEntity<?> importarCSVFuenteEstatica(MultipartFile file, Long id){
        MultipartBodyBuilder builder = new MultipartBodyBuilder();

        builder.part("file", file.getResource());
        builder.part("id", id);

        try {
            return webClient
                .post()
                .uri("admin/fuentes/csv")
                .body(BodyInserters.fromMultipartData(builder.build())) // para enviar directamente el stream de bytes se usa getResource
                .retrieve()
                .bodyToMono(ResponseEntity.class)
                .timeout(Duration.ofMinutes(4)) //TODO: mover esto al properties
                .block();
        } catch (WebClientResponseException e){
            return ResponseEntity
                .status(e.getStatusCode())
                .body(e.getResponseBodyAsString());
        } catch (Exception e) {
            if (e.getCause() instanceof TimeoutException) {
                return ResponseEntity
                    .status(HttpStatus.GATEWAY_TIMEOUT)
                    .body("El procesamiento del archivo excedió el tiempo límite de 4 minutos.");
            }

            return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error interno inesperado: " + e.getMessage());
        }
    }

    public String getBaseUrl() {return this.baseUrl;}


    public List<HechoDTO> filtrarHechos(RequestFiltrosDTO requestFiltrosDTO){

        return this.webClient.post().uri("/public/hechos")
                .bodyValue(requestFiltrosDTO)
                .retrieve()
                .bodyToFlux(HechoDTO.class)
                .collectList()
                .block();

    }


}
