package ar.edu.utn.frba.dds.models.dto.input;

import lombok.Data;
import java.util.List;

@Data
public class ManejarFuentesColeccionDTO {
  private String handle;
  private List<Long> fuenteId;
}
