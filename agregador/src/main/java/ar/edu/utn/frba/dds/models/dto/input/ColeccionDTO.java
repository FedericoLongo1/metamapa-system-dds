package ar.edu.utn.frba.dds.models.dto.input;

import ar.edu.utn.frba.dds.models.entities.Info.Criterio;
import lombok.Data;
import java.util.List;

@Data
public class ColeccionDTO {
  private String titulo;
  private String descripcion;
  private String nombreAlgoritmo;
  private List<Long> criteriosDePertenencia;
  private List<Long> fuentes;
}
