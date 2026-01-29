package ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Info;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Coordenada {
  private Double latitud;
  private Double longitud;

  public Coordenada(Double latitud, Double longitud){
    this.latitud = latitud;
    this.longitud = longitud;
  }
}
