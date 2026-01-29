package ar.edu.utn.frba.dds.models.dto.input;

import lombok.Data;

@Data
public class RequestManejarSolicitudDTO {
  private Long idUsuario;
  private Long idSolicitud;
  private String estado;
}
