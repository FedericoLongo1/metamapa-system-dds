package ar.edu.utn.frba.dds.generadordepantallas.models.dto.output;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class CriterioColeccionOutputDTO {
    private Long criterioTemplateId; // El ID de la plantilla (ej: 1)
    private String nombre;           // El nombre (ej: "Filtrar por Fecha")
    private List<RespuestaOutputDTO> respuestas;
}