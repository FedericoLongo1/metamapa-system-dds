package ar.edu.utn.frba.dds.estadisticas.models.endpoints.impl;

import ar.edu.utn.frba.dds.estadisticas.models.Informe;
import ar.edu.utn.frba.dds.estadisticas.models.dto.input.ConteoPorProvinciasDTO;
import ar.edu.utn.frba.dds.estadisticas.models.dto.input.EstadisticasEliminacionDTO;
import ar.edu.utn.frba.dds.estadisticas.models.dto.input.HechosEstadisticasDTO;
import ar.edu.utn.frba.dds.estadisticas.models.endpoints.IEndpointProvincias;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import org.springframework.web.reactive.function.client.WebClient;

@AllArgsConstructor

public class EndpointProvinciasPorCategoria implements IEndpointProvincias {

    @Override
    public void registrarEnInforme(Informe informe,
                                   List<HechosEstadisticasDTO> hechos,
                                   List<EstadisticasEliminacionDTO> solicitudes) {
        if (hechos == null || hechos.isEmpty()) return;

        Map<String, Map<String, Long>> conteos = hechos.stream()
                .filter(h -> h.getCategoriaNombre() != null && h.getProvinciaNombre() != null) // si es record: h.categoriaNombre(), h.provinciaNombre()
                .collect(Collectors.groupingBy(
                        HechosEstadisticasDTO::getCategoriaNombre,
                        Collectors.groupingBy(HechosEstadisticasDTO::getProvinciaNombre, Collectors.counting())
                ));

        // comparo primero por cantidad, luego por nombre de provincia para desempatar
        Comparator<Map.Entry<String, Long>> byCountThenName =
                Map.Entry.<String, Long>comparingByValue()
                        .thenComparing(Map.Entry::getKey);

        // por cada categoría, quedarnos Solo con la provincia top (1)
        Map<String, Map<String, Integer>> topPorCategoria = conteos.entrySet().stream()
                .map(e -> {
                    var top = e.getValue().entrySet().stream().max(byCountThenName).orElse(null);
                    if (top == null) return null;
                    return Map.entry(e.getKey(), Map.of(top.getKey(), Math.toIntExact(top.getValue())));
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

        // Pregunta 3: guardar SOLO la top por categoría
        informe.registrarHechosPorProvinciaDeCadaCategoria(topPorCategoria);
    }
}
