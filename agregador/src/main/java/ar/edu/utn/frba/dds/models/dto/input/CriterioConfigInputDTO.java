package ar.edu.utn.frba.dds.models.dto.input;

import lombok.Data;

import java.util.List;

@Data
public class CriterioConfigInputDTO {
    private Long criterioTemplateId; // ID de la plantilla de Criterio (ej: 1L para "Filtrar por fecha")
    private List<RespuestaInputDTO> respuestas;
}