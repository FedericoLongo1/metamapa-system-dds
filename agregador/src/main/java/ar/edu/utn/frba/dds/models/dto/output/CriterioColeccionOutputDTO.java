package ar.edu.utn.frba.dds.models.dto.output;

import ar.edu.utn.frba.dds.models.entities.Info.criterios.CriterioColeccion;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class CriterioColeccionOutputDTO {
    private Long criterioTemplateId; // ID de la plantilla (ej: 1 para "CriterioFecha")
    private String nombre;           // Nombre de la plantilla (ej: "Filtrar por rango de fechas")
    private List<RespuestaOutputDTO> respuestas;

    public static CriterioColeccionOutputDTO of(CriterioColeccion criterioCol) {
        // Mapea las entidades Respuesta a RespuestaOutputDTO
        List<RespuestaOutputDTO> respuestasDTO = criterioCol.getRespuestas().stream()
                .map(RespuestaOutputDTO::of)
                .toList();

        return new CriterioColeccionOutputDTO(
                criterioCol.getCriterio().getId(),
                criterioCol.getCriterio().getNombre(),
                respuestasDTO
        );
    }
}