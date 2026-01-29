package ar.edu.utn.frba.dds.estadisticas.models.dto.input;

import lombok.Builder;
import lombok.Data;
import lombok.Getter;

@Builder
@Data

public class ConteoCategoriaDTO {

  private String nombre;
  private String hecho;

  public ConteoCategoriaDTO(String nombre, String hecho){
    this.hecho = hecho;
    this.nombre = nombre;
  }

}
