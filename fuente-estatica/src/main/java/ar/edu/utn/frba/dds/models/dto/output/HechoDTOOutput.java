package ar.edu.utn.frba.dds.models.dto.output;

import ar.edu.utn.frba.dds.models.entities.Hecho;
import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Set;
import java.util.stream.Collectors;

@Builder
@Data
public class HechoDTOOutput {
  private Long id;
  private String titulo;
  private String descripcion;
  private String categoria;
  private Double latitud;
  private Double longitud;
  private LocalDateTime fechaDelAcontecimiento;
  private LocalDateTime fechaDeCarga;
  private LocalDateTime fechaDeActualizacion;
  private Boolean vigente;

  public static HechoDTOOutput of(Hecho unHecho) {
    return builder()
        .id(unHecho.getId())
        .titulo(unHecho.getTitulo())
        .descripcion(unHecho.getDescripcion())
        .categoria(unHecho.getCategoria())
        .latitud(unHecho.getLatitud())
        .longitud(unHecho.getLongitud())
        .fechaDelAcontecimiento(unHecho.getFechaDelAcontecimiento())
        .fechaDeCarga(unHecho.getFechaDeCarga())
        .fechaDeActualizacion(unHecho.getFechaDeModificacion())
        .vigente(unHecho.getVigente())
        .build();
  }
}
