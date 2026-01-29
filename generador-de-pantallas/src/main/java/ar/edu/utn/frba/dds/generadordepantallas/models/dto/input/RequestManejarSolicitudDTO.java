package ar.edu.utn.frba.dds.generadordepantallas.models.dto.input;

import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class RequestManejarSolicitudDTO {
    private Long idUsuario;
    private Long idSolicitud;
    private String estado;
}

