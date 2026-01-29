package ar.edu.utn.frba.dds.models.dto.input.georef;

import lombok.Data;

@Data
public class UbicacionGeoRefDTO {
   private String departamento_id;
   private String departamento_nombre;
   private Double lat;
   private Double lon;
   private String municipio_id;
   private String municipio_nombre;
   private String provincia_id;
   private String provincia_nombre;
}
