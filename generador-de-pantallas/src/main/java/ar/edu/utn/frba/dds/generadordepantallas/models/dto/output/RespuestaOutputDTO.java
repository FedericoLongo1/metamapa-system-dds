package ar.edu.utn.frba.dds.generadordepantallas.models.dto.output;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class RespuestaOutputDTO {
    private Long valorCriterioId; // El ID del campo (ej: 1)
    private String valor;         // El valor guardado (ej: "2024-01-01")
}