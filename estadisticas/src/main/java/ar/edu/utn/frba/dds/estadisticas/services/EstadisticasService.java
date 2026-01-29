package ar.edu.utn.frba.dds.estadisticas.services;

import ar.edu.utn.frba.dds.estadisticas.models.GeneradorDeZipsCSV;
import ar.edu.utn.frba.dds.estadisticas.models.Informe;
import ar.edu.utn.frba.dds.estadisticas.models.GeneradorDeInforme;
import ar.edu.utn.frba.dds.estadisticas.models.dto.input.EstadisticasEliminacionDTO;
import ar.edu.utn.frba.dds.estadisticas.models.dto.input.HechosEstadisticasDTO;
import ar.edu.utn.frba.dds.estadisticas.models.dto.output.CategoriaTopDTO;
import ar.edu.utn.frba.dds.estadisticas.models.dto.output.HoraTopPorCategoriaDTO;
import ar.edu.utn.frba.dds.estadisticas.models.dto.output.ProvinciaTopDeColeccionDTO;
import ar.edu.utn.frba.dds.estadisticas.models.dto.output.ProvinciaTopPorCategoriaDTO;
import ar.edu.utn.frba.dds.estadisticas.models.dto.output.SolicitudesSpamResumenDTO;
import ar.edu.utn.frba.dds.estadisticas.models.endpoints.IEndpoint;
import ar.edu.utn.frba.dds.estadisticas.models.endpoints.impl.EndpointCantidad;
import ar.edu.utn.frba.dds.estadisticas.models.endpoints.impl.EndpointCategoria;
import ar.edu.utn.frba.dds.estadisticas.models.endpoints.impl.EndpointHorarios;
import ar.edu.utn.frba.dds.estadisticas.models.endpoints.impl.EndpointProvinciasPorCategoria;
import ar.edu.utn.frba.dds.estadisticas.models.endpoints.impl.EndpointProvinciasPorColeccion;
import ar.edu.utn.frba.dds.estadisticas.models.repositories.IInformeRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;


@Service
public class EstadisticasService {
    private final IInformeRepository informeRepository;
    private final WebClient webClient;
    public EstadisticasService(@Value("${url.agregador}") String baseUrl, IInformeRepository informeRepository) {
        this.informeRepository = informeRepository;
        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    private List<HechosEstadisticasDTO> obtenerHechos() {
        return webClient.get()
                .uri("/estadisticas/hechos")
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<HechosEstadisticasDTO>>() {})
                .blockOptional().orElseGet(List::of);
    }

    private List<EstadisticasEliminacionDTO> obtenerSolicitudes() {
        return webClient.get()
                .uri("/estadisticas/solicitudes")
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<EstadisticasEliminacionDTO>>() {})
                .blockOptional().orElseGet(List::of);
    }


    @Scheduled(cron = "0 */2 * * * *")
    public void generarEstadisticas() {
        var hechos = obtenerHechos();
        var solicitudes = obtenerSolicitudes();

        List<IEndpoint> endpoints = List.of(
                new EndpointProvinciasPorColeccion(),
                new EndpointCategoria(),
                new EndpointProvinciasPorCategoria(),
                new EndpointHorarios(),
                new EndpointCantidad()
        );

        GeneradorDeInforme generadorDeInforme = new GeneradorDeInforme(endpoints);

        Informe informe = generadorDeInforme.solicitarMetricasTotales(hechos, solicitudes);

        this.informeRepository.save(informe);
    }

    public byte[] descargarInformeDeEstadisticas(){

        Optional<Informe> informeOptional = informeRepository.findTopByOrderByIdDesc();

        Informe informe = informeOptional.orElseThrow(() ->
                new RuntimeException("No se encontró el registro de estadísticas"));


        try {
            return GeneradorDeZipsCSV.generarZipConCsv(informe);
        } catch (Exception e) {
            throw new RuntimeException("Error generando ZIP de estadísticas", e);
        }
    }

    public List<ProvinciaTopDeColeccionDTO> provinciaTopPorColeccion() {
        Informe informe = this.informeRepository.findTopByOrderByIdDesc()
                .orElseThrow(() -> new RuntimeException("No se encontró el registro de estadísticas"));


        Map<String, Map<String, Integer>> porColeccionProvincia =
                informe.getHechosPorProvinciaDeCadaColeccion();

        if (porColeccionProvincia == null || porColeccionProvincia.isEmpty()) {return List.of();}
        List<ProvinciaTopDeColeccionDTO> salida = new ArrayList<>();

        porColeccionProvincia.forEach((handle, mapaProvCant) -> {
            if (mapaProvCant == null || mapaProvCant.isEmpty()) return;

            Map.Entry<String, Integer> max = mapaProvCant.entrySet()
                    .stream()
                    .max(Map.Entry.comparingByValue())
                    .orElse(null);

            if (max != null) {
                salida.add(new ProvinciaTopDeColeccionDTO(
                        handle,max.getKey(),max.getValue().longValue()));
            }
        });
        return salida;
    }

    public CategoriaTopDTO categoriaTop() {
        Informe informe = this.informeRepository.findTopByOrderByIdDesc()
                .orElseThrow(() -> new RuntimeException("No se encontró el registro de estadísticas"));


        Map<String, Long> conteoPorCategoria = informe.getCategoriaConMasHechos();

        if (conteoPorCategoria == null || conteoPorCategoria.isEmpty()) {
            return new CategoriaTopDTO("SIN_DATOS", 0L);
        }

        Map.Entry<String, Long> top = conteoPorCategoria.entrySet()
                .stream()
                .max(Map.Entry.comparingByValue())
                .orElse(null);

        if (top == null) {
            return new CategoriaTopDTO("SIN_DATOS", 0L);
        }

        return new CategoriaTopDTO(top.getKey(), top.getValue());
    }

    public List<HoraTopPorCategoriaDTO> horaTopPorCategoria() {
        Informe informe = this.informeRepository.findTopByOrderByIdDesc()
                .orElseThrow(() -> new RuntimeException("No se encontró el registro de estadísticas"));

        // Mapa: categoría -> (hora -> cantidad)
        Map<String, Map<Integer, Integer>> porCategoriaHoras = informe.getHechosPorHoraDeCadaCategoria();
        if (porCategoriaHoras == null || porCategoriaHoras.isEmpty()) return List.of();

        List<HoraTopPorCategoriaDTO> salida = new ArrayList<>();

        porCategoriaHoras.forEach((categoria, mapaHoraCantidad) -> {
            if (mapaHoraCantidad == null || mapaHoraCantidad.isEmpty()) return;

            // Tomamos la hora con mayor cantidad para esa categoría
            Map.Entry<Integer, Integer> max = mapaHoraCantidad.entrySet().stream()
                    .filter(e -> e.getKey() != null && e.getValue() != null)
                    .max(Map.Entry.comparingByValue())
                    .orElse(null);

            if (max != null) {
                salida.add(new HoraTopPorCategoriaDTO(
                        categoria,max.getKey(),max.getValue().longValue()));
            }
        });
        return salida;
    }


    public List<ProvinciaTopPorCategoriaDTO> provinciaTopPorCategoria() {
        Informe informe = this.informeRepository.findTopByOrderByIdDesc()
                .orElseThrow(() -> new RuntimeException("No se encontró el registro de estadísticas"));

        // Mapa: categoría -> (provincia -> cantidad)
        Map<String, Map<String, Integer>> porCategoriaProvincia = informe.getHechosPorProvinciaDeCadaCategoria();
        if (porCategoriaProvincia == null || porCategoriaProvincia.isEmpty()) return List.of();

        List<ProvinciaTopPorCategoriaDTO> salida = new ArrayList<>();

        porCategoriaProvincia.forEach((categoria, mapaProvCant) -> {
            if (mapaProvCant == null || mapaProvCant.isEmpty()) return;

            Map.Entry<String, Integer> max = mapaProvCant.entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .orElse(null);

            if (max != null) {
                salida.add(new ProvinciaTopPorCategoriaDTO(
                        categoria,max.getKey(),max.getValue().longValue()));
            }
        });
        return salida;
    }

    public SolicitudesSpamResumenDTO solicitudesSpamResumen() {
        Informe informe = this.informeRepository.findTopByOrderByIdDesc()
                .orElseThrow(() -> new RuntimeException("No se encontró el registro de estadísticas"));

        long spam = Optional.ofNullable(informe.getCantidadDeSolicitudesSpam()).orElse(0);
        long totales = spam;
        double porcentaje = (totales == 0) ? 0.0 : (spam * 100.0) / totales;

        return new SolicitudesSpamResumenDTO(totales, spam, porcentaje);
    }
}


