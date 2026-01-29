package ar.edu.utn.frba.dds.models.dto.input;

import lombok.Data;
import java.util.List;
@Data
public class ActualizarColeccionDTO {
  private String handle;
  private ColeccionInputDTO nuevaColeccion;
}
