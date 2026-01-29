package ar.edu.utn.frba.dds.models.dto.input.georef;

import lombok.Data;

@Data
public class GeoRefResponseDTO {
  private ParametrosGeoRefDTO parametros;
  private UbicacionGeoRefDTO ubicacion;
}
