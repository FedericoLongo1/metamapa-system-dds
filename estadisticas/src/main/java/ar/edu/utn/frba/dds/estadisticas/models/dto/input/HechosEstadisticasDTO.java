package ar.edu.utn.frba.dds.estadisticas.models.dto.input;

import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
  @Data
  @NoArgsConstructor
public class HechosEstadisticasDTO {

    private String coleccionHandle;
    private String coleccionTitulo;
    private String categoriaNombre;
    private String provinciaNombre;
    private Integer horaDelDia;


    public HechosEstadisticasDTO(String coleccionHandle, String coleccionTitulo, String categoriaNombre, String provinciaNombre, Integer horaDelDia) {
    this.coleccionHandle = coleccionHandle;
    this.coleccionTitulo = coleccionTitulo;
    this.categoriaNombre = categoriaNombre;
    this.provinciaNombre = provinciaNombre;
    this.horaDelDia = horaDelDia;
    }

  }