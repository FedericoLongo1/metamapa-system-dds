package ar.edu.utn.frba.dds.models.entities.Fuente;

import ar.edu.utn.frba.dds.models.dto.input.HechoFuenteEstaticaDTO;
import ar.edu.utn.frba.dds.models.dto.output.SolicitudDeEliminacionOutputDTO;
import ar.edu.utn.frba.dds.models.entities.Info.Hecho;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

@NoArgsConstructor
@SuperBuilder

@Entity
@DiscriminatorValue(value = "ESTATICA")
public class FuenteEstatica extends Fuente{

  public static Fuente of(String url, TipoFuente tipoFuente) {
    return FuenteEstatica.builder()
        .url(url)
        .hechos(new ArrayList<>())
        .build();
  }

    @Override
    public List<Hecho> hechosDesdeFuente(WebClient client, String nombreArchivo){
      String baseUrl = this.getUrl() + "/hechos";
      if(!nombreArchivo.isEmpty()) {
          baseUrl = baseUrl + "?path=" + nombreArchivo;
      }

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
            .bodyToFlux(HechoFuenteEstaticaDTO.class)
            .map((hecho -> {
              Hecho unHecho = Hecho.of(hecho);
              unHecho.setFuente(this);
              return unHecho;
            }))
            .collectList();
    }


    @Override
    public List<Hecho> buscarHechosActualizadosRecientemente(WebClient webClient) {
        return webClient.get()
                .uri(this.getUrl() + "/hechos/hechosActualizados") //TODO chequear que la url este bien
                .retrieve()
                .bodyToFlux(HechoFuenteEstaticaDTO.class)
                .map(json -> {

                  Hecho unHecho = Hecho.of(json);
                  unHecho.setFuente(this);
                  return unHecho;

                    /*Hecho hecho = new Hecho();
                    hecho.setTitulo(json.get("titulo").asText());
                    hecho.setDescripcion(json.get("descripcion").asText());
                    String fechaTexto = json.getFechaDelAcontecimiento();
                    LocalDate fecha;

                    try {
                        fecha = LocalDateTime.parse(fechaTexto, DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS")).toLocalDate();
                        System.out.println("Parseado con segundos y milisegundos");
                    } catch (DateTimeParseException e1) {
                        try {
                            fecha = LocalDateTime.parse(fechaTexto, DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm")).toLocalDate();
                            System.out.println("Parseado sin segundos");
                        } catch (DateTimeParseException e2) {
                            try {
                                fecha = LocalDate.parse(fechaTexto, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                                System.out.println("Parseado como solo fecha");
                            } catch (DateTimeParseException e3) {
                                System.out.println("Error al parsear fecha: " + fechaTexto);
                                throw new RuntimeException("Formato de fecha no soportado: " + fechaTexto, e3);
                            }
                        }
                    }
                    hecho.setFechaDelAcontecimiento(fecha);
                    */
                  // return hecho;
                })
                .collectList()
                .block();
    }

    @Override
    public void actualizarVigenciaHecho(WebClient client, Long idHecho) {
    String url = this.getUrl() + "/hechos?id=" + idHecho;
    client.patch()
        .uri(url)
        .retrieve()
        .bodyToMono(Void.class)
        .block();
  }
}
