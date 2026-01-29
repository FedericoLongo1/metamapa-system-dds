package ar.edu.utn.frba.dds.models.dto.input;

import lombok.Data;

@Data
public class CambiarAlgoritmoConsensoDTO {
  private Long user_id;
  private String handle;
  private String algoritmo;


}
