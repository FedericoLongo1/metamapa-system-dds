package ar.edu.utn.frba.dds.estadisticas.models.endpoints.impl;

import ar.edu.utn.frba.dds.estadisticas.models.Informe;
import ar.edu.utn.frba.dds.estadisticas.models.dto.input.ConteoPorHorarioDTO;
import ar.edu.utn.frba.dds.estadisticas.models.dto.input.ConteoPorProvinciasDTO;
import ar.edu.utn.frba.dds.estadisticas.models.dto.input.EstadisticasEliminacionDTO;
import ar.edu.utn.frba.dds.estadisticas.models.dto.input.HechosEstadisticasDTO;
import ar.edu.utn.frba.dds.estadisticas.models.endpoints.IEndpointHorarios;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.reactive.function.client.WebClient;

@Getter
@Setter
@AllArgsConstructor
public class EndpointHorarios implements IEndpointHorarios {

    @Override
    public void registrarEnInforme(Informe informe,
                                   List<HechosEstadisticasDTO> hechos,
                                   List<EstadisticasEliminacionDTO> solicitudes) {
        if (hechos == null || hechos.isEmpty()) return;

        Map<String, Map<Integer, Long>> conteos = hechos.stream()
                .filter(h -> h.getCategoriaNombre() != null && h.getHoraDelDia() != null) // si es record: h.categoriaNombre(), h.horaDelDia()
                .collect(Collectors.groupingBy(
                        HechosEstadisticasDTO::getCategoriaNombre,
                        Collectors.groupingBy(HechosEstadisticasDTO::getHoraDelDia, Collectors.counting())
                ));

        // comparo primero por cantidad, luego por hora (0-23) para desempatar de forma determinística
        Comparator<Map.Entry<Integer, Long>> byCountThenHour =
                Map.Entry.<Integer, Long>comparingByValue()
                        .thenComparingInt(Map.Entry::getKey);

        // por cada categoría, quedarnos SOLO con la hora top (1)
        Map<String, Map<Integer, Integer>> topPorCategoria = conteos.entrySet().stream()
                .map(e -> {
                    var top = e.getValue().entrySet().stream().max(byCountThenHour).orElse(null);
                    if (top == null) return null;
                    return Map.entry(e.getKey(), Map.of(top.getKey(), Math.toIntExact(top.getValue())));
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

        // Pregunta 4: guardar SOLO la hora top por categoría
        informe.registrarhechosPorHora(topPorCategoria); // ojo: método con 'h' minúscula en 'hechos'
    }

}
