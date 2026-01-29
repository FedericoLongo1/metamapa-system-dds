package ar.edu.utn.frba.dds.models.dto.input;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Data
public class HechoFuenteDinamicaDTO {
  private Long id;
  private String titulo;
  private String descripcion;
  private String categoria;
  private Double latitud;
  private Double longitud;
  private LocalDateTime fechaDelAcontecimiento;
  private LocalDateTime fechaDeCarga;
  private LocalDateTime fechaDeModificacion;
  private List<String> contenidoMultimedia;
  private Boolean vigente;
}

