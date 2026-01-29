package ar.edu.utn.frba.dds.models.entities.Fuente;

import ar.edu.utn.frba.dds.models.dto.input.HechoFuenteProxyDTO;
import ar.edu.utn.frba.dds.models.dto.output.SolicitudDeEliminacionOutputDTO;
import ar.edu.utn.frba.dds.models.entities.Info.Hecho;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.springframework.http.HttpMethod;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import java.util.ArrayList;
import java.util.List;

@NoArgsConstructor
@SuperBuilder

@Entity
@DiscriminatorValue(value = "PROXY")
public class FuenteProxy extends Fuente{

    public static Fuente of(String url, TipoFuente tipoFuente) {
        return FuenteProxy.builder()
            .url(url)
            .hechos(new ArrayList<>())
            .build();
    }

    @Override
    public List<Hecho> hechosDesdeFuente(WebClient client, String nombreArchivo) {
        String baseUrl = this.getUrl() + "/hechos";
        List<Hecho> hechos = obtenerResponseDTO(client, baseUrl).block();

        if (hechos == null) {
            return List.of(); // por si el Mono falla silenciosamente
        }
        this.actualizarHechos(hechos);
        return hechos;
    }

    public Mono<List<Hecho>> obtenerResponseDTO(WebClient client, String url) {
        return client.get()
            .uri(url)
            .retrieve()
            .bodyToFlux(HechoFuenteProxyDTO.class)
            .map((hecho -> {
                Hecho unHecho = Hecho.of(hecho);
                unHecho.setFuente(this);
                return unHecho;
            }))
            .collectList();
    }

    @Override
    public List<Hecho> buscarHechosActualizadosRecientemente(WebClient client) {
        String baseUrl = this.getUrl() + "/hechosActualizados";
        List<Hecho> hechos = obtenerResponseDTO(client, baseUrl).block();
        return hechos;
    }

    @Override
    public void actualizarVigenciaHecho(WebClient client, Long idHecho) {
        /*
        String url = this.getUrl() + "/hecho";
        client.method(HttpMethod.PATCH)
                .uri(url)
                .bodyValue(solicitudDeEliminacionDTO)
                .retrieve()
                .toBodilessEntity()
                .block();
*/
    }

}
