package ar.edu.utn.frba.dds.generadordepantallas.services;

import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.HechoDTO;
import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.PaginaDTO;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.List;
import java.util.Optional;
import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.CategoriaDTO;
import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.HechoDTO;
import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.HechoInputDTO;
import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.HechoOutputDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
public class DinamicaService {

    private final WebClient webClient;
    @Getter
    private final String baseUrl;

    public DinamicaService(@Value("${url.fuenteDinamica}") String baseUrl) {
      this.baseUrl = baseUrl;
        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .build();
    }



    public PaginaDTO<HechoDTO> obtenerHechosContribuyente(Long id, int page, int size) {
        try {
            return webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/hechos/paginados")
                            .queryParam("id_contribuyente", id)
                            .queryParam("page", page)
                            .queryParam("size", size)
                            .build())
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<PaginaDTO<HechoDTO>>() {
                    })
                    .block();
        } catch (Exception ex) {
            PaginaDTO<HechoDTO> vacia = new PaginaDTO<>();
            vacia.setContent(List.of());
            return vacia;
        }
    }

    public HechoDTO obtenerHechoPorId(Long id){
        try {
            return webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/hechos/id/{id}")
                            .build(id))
                    .retrieve()
                    .bodyToMono(HechoDTO.class)
                    .block();
        } catch (Exception ex) {
            System.out.println("PORQUE NO ANDAS");
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El hecho solicitado no existe");
        }
    }

     public HechoOutputDTO subirHecho(HechoInputDTO hechoDTO, List<MultipartFile> archivos) {
        MultipartBodyBuilder builder = new MultipartBodyBuilder();

        // Campos simples
        builder.part("titulo", hechoDTO.getTitulo());
        builder.part("descripcion", hechoDTO.getDescripcion());
        builder.part("categoria", hechoDTO.getCategoria());
        builder.part("latitud", hechoDTO.getLatitud());
        builder.part("longitud", hechoDTO.getLongitud());
        builder.part("fechaDelAcontecimiento", hechoDTO.getFechaDelAcontecimiento());
        builder.part("id_usuario", hechoDTO.getId_usuario());

        // Etiquetas (pueden venir duplicadas)
        hechoDTO.getEtiquetas().forEach(etiqueta -> builder.part("etiquetas", etiqueta));


        // Archivos multimedia
         if (archivos != null) {
             archivos.stream()
                     .filter(file -> file != null && !file.isEmpty())
                     .forEach(file -> builder.part("multimedia", file.getResource())
                             .filename(file.getOriginalFilename())
                             .contentType(file.getContentType() != null
                                     ? MediaType.parseMediaType(file.getContentType())
                                     : MediaType.APPLICATION_OCTET_STREAM));
         }
        return webClient.post()
                .uri("/hechos")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(BodyInserters.fromMultipartData(builder.build()))
                .retrieve()
                .bodyToMono(HechoOutputDTO.class)
                .block();
    }
      
    public Mono<List<CategoriaDTO>> obtenerCategorias() {
        return webClient.get()
                .uri("/categorias")
                .retrieve()
                .bodyToFlux(CategoriaDTO.class)
                .collectList();
    }
}