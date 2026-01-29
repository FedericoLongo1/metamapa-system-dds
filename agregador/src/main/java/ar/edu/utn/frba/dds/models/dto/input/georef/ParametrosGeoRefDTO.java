package ar.edu.utn.frba.dds.models.dto.input.georef;

import lombok.Data;
import java.util.List;

@Data
public class ParametrosGeoRefDTO {
  private Boolean aplanar;
  private List<String> campos;
  private String formato;
  private Double lat;
  private Double lon;
}
