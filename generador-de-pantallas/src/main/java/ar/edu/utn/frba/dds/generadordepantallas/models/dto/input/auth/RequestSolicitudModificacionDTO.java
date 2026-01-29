package ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.auth;

import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.modificacionesHechoDTO;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RequestSolicitudModificacionDTO {

  private Long id;

  private modificacionesHechoDTO cambios;

}
