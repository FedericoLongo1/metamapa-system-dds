package ar.edu.utn.frba.dds.generadordepantallas.services;

import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.*;
import ar.edu.utn.frba.dds.generadordepantallas.models.dto.output.ColeccionOutputDTO;
import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.ColeccionDTO;
import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class ColeccionService {
    private WebClient webClient;
    public ColeccionService(
            WebClient.Builder webClientBuilder,
            @Value("${url.agregador}") String baseUrl) {
        this.webClient = webClientBuilder.baseUrl(baseUrl).build();
  }



    public PaginaDTO<ColeccionDTO> obtenerColecciones(int page, int size) {
        try {
            return webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/public/coleccion/paginados")
                            .queryParam("page", page)
                            .queryParam("size", size)
                            .build())
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<PaginaDTO<ColeccionDTO>>() {})
                    .block();
        } catch (Exception ex) {
            PaginaDTO<ColeccionDTO> vacia = new PaginaDTO<>();
            vacia.setContent(List.of());
            return vacia;
        }
    }

    public List<ColeccionOutputDTO> obtenerTodasLasColecciones() {
        return webClient.get()
                .uri("/public/coleccion")
                .retrieve()
                .bodyToFlux(ColeccionOutputDTO.class)
                .collectList().block();
    }
    public List<FuenteDTO> obtenerTodosLasFuentes() {
        return webClient.get()
                .uri("/admin/fuentes")
                .retrieve()
                .bodyToFlux(FuenteDTO.class)
                .collectList().block();
    }
    public List<CriterioTemplateDTO> obtenerTodosLosCriterios() {
        return webClient.get()
                .uri("/public/criterios")
                .retrieve()
                .bodyToFlux(CriterioTemplateDTO.class)
                .collectList().block();
    }
    public ColeccionOutputDTO editarColeccion(String handle, ColeccionInputDTO coleccionInput) {
        // Armar el DTO que espera el agregador
        ActualizarColeccionDTO peticion = new ActualizarColeccionDTO();
        peticion.setHandle(handle);
        peticion.setNuevaColeccion(coleccionInput); // <-- Usa el DTO de entrada

        return webClient.put()
                .uri("/admin/coleccion")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(peticion)
                .retrieve()
                .bodyToMono(ColeccionOutputDTO.class) // Espera recibir la colección actualizada
                .block();
    }
    public ColeccionOutputDTO subirColeccion(ColeccionInputDTO coleccionInput) {

        return webClient.post()
                .uri("/admin/coleccion")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(coleccionInput) // <-- Envía el DTO directamente
                .retrieve()
                .bodyToMono(ColeccionOutputDTO.class)
                .block();
    }

    public ColeccionOutputDTO buscarPorHandle(String handle) {
        System.out.println("handle de coleccion:"+ handle);
        ColeccionOutputDTO coleccion = webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/public/coleccion/{handle}")
                        .build(handle))
                .retrieve()
                .bodyToMono(ColeccionOutputDTO.class)
                .block();

        return coleccion;
    }

    public List<ColeccionDTO> buscarSugeridas(String q, Integer limit) {
        try {
            return webClient.get()
                    .uri(ub -> {
                        // ✅ usar el endpoint correcto del agregador
                        var b = ub.path("/public/coleccionesSugeridas");
                        Optional.ofNullable(q).map(String::trim).filter(s -> !s.isEmpty())
                                .ifPresent(s -> b.queryParam("q", s));
                        Optional.ofNullable(limit).filter(l -> l > 0)
                                .ifPresent(l -> b.queryParam("limit", l));
                        return b.build();
                    })
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, r -> r.createException())
                    .bodyToMono(new ParameterizedTypeReference<List<ColeccionDTO>>() {})
                    .block(Duration.ofSeconds(5));
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }


  }
    






