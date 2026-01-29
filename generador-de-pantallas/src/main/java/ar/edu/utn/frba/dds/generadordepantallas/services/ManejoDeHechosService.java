package ar.edu.utn.frba.dds.generadordepantallas.services;

import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.HechoDTO;
import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.RequestEstadoDTO;
import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.RequestManejarSolicitudDTO;
import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.RequestSolicitudDeEliminacionDTO;
import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.SolicitudDeEliminacionDTO;
import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.SolicitudDeModificacionDTO;
import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.auth.RequestSolicitudModificacionDTO;
import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.modificacionesHechoDTO;
import java.io.IOException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;


import java.util.List;
import reactor.core.publisher.Mono;

@Service
public class ManejoDeHechosService {
    private final WebClient webClientDinamica;
    private final String baseUrlAgregador;
    private final String baseUrlDinamica;
    private final WebClient webClientAgregador;


    public ManejoDeHechosService(WebClient.Builder builder,
                                 @Value("${url.fuenteDinamica}") String baseDinamica,
                                 @Value("${url.agregador}") String baseAgregador) {
        this.webClientDinamica = builder.baseUrl(baseDinamica).build();
        this.webClientAgregador = builder.baseUrl(baseAgregador).build();
        this.baseUrlAgregador = baseAgregador;
        this.baseUrlDinamica = baseDinamica;
    }

    // devuelve un Mono con la lista completa
    public List<HechoDTO> obtenerHechosPendientes() {
        return webClientDinamica.get().uri("/hechosPendientes")
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<HechoDTO>>() {})
                .blockOptional()
                .orElseGet(List::of);
    }

    public HechoDTO obtenerHechoPorId(Long id) {
        return webClientAgregador.get().uri("public/hechos/{id}", id)
                .retrieve()
                .bodyToMono(HechoDTO.class)
                .blockOptional()
                .orElse(null);
    }

    public SolicitudDeEliminacionDTO obtenerEliminacionPorID(Long id) {
        return webClientAgregador.get().uri("/admin/solicitudEliminacion/{id}", id)
                .retrieve()
                .bodyToMono(SolicitudDeEliminacionDTO.class)
                .blockOptional()
                .orElse(null);
    }


    public List<SolicitudDeModificacionDTO> obtenerSolicitudesDeModificacionPendientes() {
        return webClientDinamica.get().uri("/solicitudesPendientes")
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<SolicitudDeModificacionDTO>>() {})
                .blockOptional()
                .orElseGet(List::of);

    }

    public SolicitudDeModificacionDTO obtenerSolicitudDeModificacionPendiente(Long id) {
        return webClientDinamica.get().uri("/solicitudModificacion/{id}", id).retrieve().bodyToMono(SolicitudDeModificacionDTO.class).block();
    }

    public ResponseEntity manejarSolicitudDeModificacion(RequestEstadoDTO dto) {
        return webClientDinamica
            .post()
            .uri("/estadoSolicitud")
            .bodyValue(dto)
            .retrieve()
            .bodyToMono(ResponseEntity.class)
            .block();
    }

    public ResponseEntity manejarRevision(RequestEstadoDTO dto) {
        return webClientDinamica
            .post()
            .uri("/hechosPendientes")
            .bodyValue(dto)
            .retrieve()
            .bodyToMono(ResponseEntity.class)
            .block();
    }

    public void modificar(Long idSolicitud, RequestManejarSolicitudDTO body) {
        webClientAgregador.patch()
                .uri("/admin/solicitud")
                .bodyValue(body)
                .retrieve()
                .toBodilessEntity()
                .block();
    }

    public List<SolicitudDeEliminacionDTO> obtenerSolicitudesDeEliminacion(){
        return webClientAgregador.get().uri("/admin/solicitud")
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<SolicitudDeEliminacionDTO>>() {})
                .blockOptional()
                .orElseGet(List::of);
    }

    public void crearSolicitudDeEliminacion(RequestSolicitudDeEliminacionDTO body) {
        webClientAgregador.post()
            .uri("/public/solicitud")
            .bodyValue(body)
            .retrieve()
            .toBodilessEntity()
            .block();
    }


    public void crearSolicitudDeModificaicon(RequestSolicitudModificacionDTO request,
                                             List<MultipartFile> archivos) {

        try {
            MultipartBodyBuilder builder = new MultipartBodyBuilder();

            // Parte JSON
            builder.part("datos", request)
                .contentType(MediaType.APPLICATION_JSON);

            // Parte FILES
            if (archivos != null && !archivos.isEmpty()) {
                for (MultipartFile file : archivos) {

                    ByteArrayResource resource = new ByteArrayResource(file.getBytes()) {
                        @Override
                        public String getFilename() {
                            return file.getOriginalFilename();
                        }
                    };

                    builder.part("multimedia", resource)
                        .filename(file.getOriginalFilename())
                        .contentType(
                            file.getContentType() != null
                                ? MediaType.parseMediaType(file.getContentType())
                                : MediaType.APPLICATION_OCTET_STREAM
                        );
                }
            }

            // Enviar multipart
            webClientAgregador.post()
                .uri("/public/redirigirModificacion")
                .body(BodyInserters.fromMultipartData(builder.build()))
                .retrieve()
                .toBodilessEntity()
                .block();

        } catch (Exception e) {
            throw new RuntimeException("Error al crear solicitud de modificación", e);
        }
    }

    public String getBaseUrlAgregador() {return this.baseUrlAgregador;}

    public String getBaseUrlDinamica() {return this.baseUrlDinamica;}

}

