package ar.edu.utn.frba.dds.generadordepantallas.models.dto.input;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RequestSolicitudDeEliminacionDTO {
    private Long id_hecho;
    private String contenido;
}
