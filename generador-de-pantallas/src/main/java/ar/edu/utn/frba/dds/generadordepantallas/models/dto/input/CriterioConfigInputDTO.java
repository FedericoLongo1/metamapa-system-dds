package ar.edu.utn.frba.dds.generadordepantallas.models.dto.input;

import lombok.Data;

import java.util.List;

@Data
public class CriterioConfigInputDTO {
    private Long criterioTemplateId;
    private List<RespuestaInputDTO> respuestas;
}