package ar.edu.utn.frba.dds.estadisticas.models.endpoints.impl;

import ar.edu.utn.frba.dds.estadisticas.models.Informe;
import ar.edu.utn.frba.dds.estadisticas.models.dto.input.ConteoCategoriaDTO;
import ar.edu.utn.frba.dds.estadisticas.models.dto.input.EstadisticasEliminacionDTO;
import ar.edu.utn.frba.dds.estadisticas.models.dto.input.HechosEstadisticasDTO;
import ar.edu.utn.frba.dds.estadisticas.models.endpoints.IEndpointCategoria;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import org.springframework.web.reactive.function.client.WebClient;

@AllArgsConstructor

public class EndpointCategoria implements IEndpointCategoria {
  @Override
  public void registrarEnInforme(Informe informe,
                                 List<HechosEstadisticasDTO> hechos,
                                 List<EstadisticasEliminacionDTO> solicitudes) {
    if (hechos == null || hechos.isEmpty()) {
      informe.registrarCategoriaConMasHechos(Collections.emptyMap());
      return;
    }
    Map<String, Long> conteoPorCategoria = hechos.stream()
            .filter(h -> h.getCategoriaNombre() != null)                  // si es record: h.categoriaNombre() != null
            .collect(Collectors.groupingBy(
                    HechosEstadisticasDTO::getCategoriaNombre,               // si es record: HechosEstadisticasDTO::categoriaNombre
                    Collectors.counting()));

    if (conteoPorCategoria.isEmpty()) {
      informe.registrarCategoriaConMasHechos(Collections.emptyMap());
      return;
    }

    // desempate  por nombre de categoría ascendente
    Map.Entry<String, Long> top = conteoPorCategoria.entrySet().stream()
            .max(Comparator.<Map.Entry<String, Long>>comparingLong(Map.Entry::getValue)
                    .thenComparing(Map.Entry::getKey))
            .get();


    informe.registrarCategoriaConMasHechos(Collections.singletonMap(top.getKey(), top.getValue()));
  }
}
