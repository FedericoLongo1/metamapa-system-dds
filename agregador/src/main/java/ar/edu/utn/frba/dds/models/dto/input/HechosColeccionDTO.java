package ar.edu.utn.frba.dds.models.dto.input;

import lombok.Data;

@Data
public class HechosColeccionDTO {
  private String handle;
  private Boolean curado;
  private FiltroDTO filtros;
}
