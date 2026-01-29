package ar.edu.utn.frba.dds.models.dto.input;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class HechoFuenteProxyDTO {
  private Long id;
  private String titulo;
  private String descripcion;
  private String categoria;
  private String nombreArchivo;
  private Double latitud;
  private Double longitud;
  private LocalDateTime fechaDelAcontecimiento;
  private LocalDateTime fechaDeCarga;
  private LocalDateTime fechaDeModificacion;
  private String fuenteExterna;
  private Boolean vigente;
}

