package ar.edu.utn.frba.dds.generadordepantallas.models.dto.input;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HechoDTO {
  private Long id;
  private String titulo;
  private String descripcion;
  private String categoria;
  private String lugarDelAcontecimiento;
  private Long id_usuario;
  private Double latitud;
  private Double longitud;
  private String fechaDelAcontecimiento;
  private String fechaDeCarga;
  private String fechaDeModificacion;
  private List<String> contenidoMultimedia;
  private List<String> etiquetas;
  private String estadoRevision;
  private Boolean vigente;
  private SugerenciasDTO sugerencias;
}