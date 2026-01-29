package ar.edu.utn.frba.dds.fuentedinamicaservice.models.dtos.input;

import ar.edu.utn.frba.dds.fuentedinamicaservice.models.dtos.output.SugerenciasDTO;
import lombok.Data;

@Data
public class RequestEstadoDTO {
 private Long id; // un hecho o una solicitud
 private String estado;
 private Long idAdmin;
 private SugerenciasDTO sugerencias;
}
