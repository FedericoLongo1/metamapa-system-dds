package ar.edu.utn.frba.dds.models.dto.input;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RequestModificacionDTO {
  private Long id;
  private cambiosHechoDTO cambios;
}
