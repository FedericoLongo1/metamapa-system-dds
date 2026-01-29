package ar.edu.utn.frba.dds.generadordepantallas.services;

import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.Collections;
import java.util.List;

@Service
public class EstadisticasService {

    private final WebClient webClient;

    public EstadisticasService(@Value("${url.estadisticas}") String baseUrl) {
        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    public CategoriaTopDTO obtenerCategoriaTop() {
        try {
            // Intenta llamar al microservicio de Estadísticas
            CategoriaTopDTO result = webClient.get().uri("/categoria/top")
                    .retrieve()
                    .bodyToMono(CategoriaTopDTO.class)
                    .block();
            // Si block devuelve null (caso borde), devolvemos el valor por defecto
            return result != null ? result : new CategoriaTopDTO("N/A", 0L);
        } catch (WebClientResponseException.InternalServerError e) {
            // Maneja el error 500 (Ej. Informe no generado en Estadísticas)
            System.err.println("ERROR 500 al obtener CategoriaTop. Devolviendo valores por defecto.");
            return new CategoriaTopDTO("N/A", 0L);
        } catch (Exception e) {
            // Maneja fallos de conexión, timeouts u otros errores inesperados
            System.err.println("ERROR de conexión o desconocido al obtener CategoriaTop. Causa: " + e.getMessage());
            return new CategoriaTopDTO("ERROR", 0L);
        }
    }

    public SolicitudesSpamResumenDTO obtenerSolicitudesSpamResumen() {
        try {
            return webClient.get().uri("/cantidadDeSpam")
                    .retrieve()
                    .bodyToMono(SolicitudesSpamResumenDTO.class)
                    .block();
        } catch (WebClientResponseException.InternalServerError e) {
            System.err.println("ERROR 500 al obtener SolicitudesSpamResumen. Devolviendo valores por defecto.");
            return new SolicitudesSpamResumenDTO(0L, 0L, 0.0);
        } catch (Exception e) {
            System.err.println("ERROR de conexión o desconocido al obtener SolicitudesSpamResumen. Causa: " + e.getMessage());
            return new SolicitudesSpamResumenDTO(0L, 0L, 0.0);
        }
    }

    public List<HoraTopPorCategoriaDTO> obtenerHoraTopPorCategoria() {
        try {
            List<HoraTopPorCategoriaDTO> result = webClient.get().uri("/categoria/horaDelDia")
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<List<HoraTopPorCategoriaDTO>>() {})
                    .block();
            return result != null ? result : Collections.emptyList();
        } catch (WebClientResponseException.InternalServerError e) {
            System.err.println("ERROR 500 al obtener HoraTopPorCategoria. Devolviendo lista vacía.");
            return Collections.emptyList();
        } catch (Exception e) {
            System.err.println("ERROR de conexión o desconocido al obtener HoraTopPorCategoria. Causa: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public List<ProvinciaTopPorCategoriaDTO> obtenerProvinciaTopPorCategoria() {
        try {
            List<ProvinciaTopPorCategoriaDTO> result = webClient.get().uri("/provincia/categoria")
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<List<ProvinciaTopPorCategoriaDTO>>() {})
                    .block();
            return result != null ? result : Collections.emptyList();
        } catch (WebClientResponseException.InternalServerError e) {
            System.err.println("ERROR 500 al obtener ProvinciaTopPorCategoria. Devolviendo lista vacía.");
            return Collections.emptyList();
        } catch (Exception e) {
            System.err.println("ERROR de conexión o desconocido al obtener ProvinciaTopPorCategoria. Causa: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public List<ProvinciaTopDeColeccionDTO> obtenerProvinciaTopPorColeccion() {
        try {
            List<ProvinciaTopDeColeccionDTO> result = webClient.get().uri("/provincia/coleccion")
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<List<ProvinciaTopDeColeccionDTO>>() {})
                    .block();
            return result != null ? result : Collections.emptyList();
        } catch (WebClientResponseException.InternalServerError e) {
            System.err.println("ERROR 500 al obtener ProvinciaTopPorColeccion. Devolviendo lista vacía.");
            return Collections.emptyList();
        } catch (Exception e) {
            System.err.println("ERROR de conexión o desconocido al obtener ProvinciaTopPorColeccion. Causa: " + e.getMessage());
            return Collections.emptyList();
        }
    }
}
