package ar.edu.utn.frba.dds.models.dto.output;

import ar.edu.utn.frba.dds.models.entities.Info.criterios.Respuesta;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RespuestaOutputDTO {
    private Long valorCriterioId; // ID del campo (ej: 1 para "fecha_desde")
    private String valor;         // Valor guardado (ej: "2024-01-01")

    public static RespuestaOutputDTO of(Respuesta respuesta) {
        return new RespuestaOutputDTO(
                respuesta.getValorCriterio().getId(),
                respuesta.getRespuesta()
        );
    }
}