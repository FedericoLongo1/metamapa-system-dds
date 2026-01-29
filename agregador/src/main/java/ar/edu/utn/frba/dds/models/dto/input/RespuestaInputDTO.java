package ar.edu.utn.frba.dds.models.dto.input;

import lombok.Data;

@Data
public class RespuestaInputDTO {
    private Long valorCriterioId; // ID del ValorCriterio (del campo "fecha_desde")
    private String valor;         // El valor (ej: "2024-01-01")
}