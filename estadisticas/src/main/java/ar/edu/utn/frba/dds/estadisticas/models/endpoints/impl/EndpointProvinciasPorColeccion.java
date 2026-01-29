package ar.edu.utn.frba.dds.estadisticas.models.endpoints.impl;

import ar.edu.utn.frba.dds.estadisticas.models.Informe;
import ar.edu.utn.frba.dds.estadisticas.models.dto.input.ConteoCategoriaDTO;
import ar.edu.utn.frba.dds.estadisticas.models.dto.input.ConteoPorProvinciasDTO;
import ar.edu.utn.frba.dds.estadisticas.models.dto.input.EstadisticasEliminacionDTO;
import ar.edu.utn.frba.dds.estadisticas.models.dto.input.HechosEstadisticasDTO;
import ar.edu.utn.frba.dds.estadisticas.models.endpoints.IEndpointProvincias;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import org.springframework.web.reactive.function.client.WebClient;

@AllArgsConstructor

public class EndpointProvinciasPorColeccion implements IEndpointProvincias {
    @Override
    public void registrarEnInforme(Informe informe,
                                   List<HechosEstadisticasDTO> hechos,
                                   List<EstadisticasEliminacionDTO> solicitudes) {
        if (hechos == null || hechos.isEmpty()) {
            // nada que registrar
            return;
        }

        // colección -> (provincia -> cantidad)
        Map<String, Map<String, Integer>> porColeccionProvincia = hechos.stream()
                .filter(h -> h.getColeccionHandle() != null && h.getProvinciaNombre() != null)
                .collect(Collectors.groupingBy(
                        HechosEstadisticasDTO::getColeccionHandle,
                        Collectors.groupingBy(
                                HechosEstadisticasDTO::getProvinciaNombre,
                                Collectors.collectingAndThen(Collectors.counting(), Long::intValue)
                        )
                ));

        // Guardamos el mapa completo en el Informe (Pregunta 1)
        informe.registrarHechosPorProvinciaDeCadaColeccion(porColeccionProvincia);
    }

}


