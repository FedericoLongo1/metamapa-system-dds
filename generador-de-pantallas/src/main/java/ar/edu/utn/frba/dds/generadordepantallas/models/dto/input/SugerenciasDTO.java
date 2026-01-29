package ar.edu.utn.frba.dds.generadordepantallas.models.dto.input;


import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SugerenciasDTO {
  private String titulo;
  private String descripcion;
  private String categoria;
  private String ubicacion;
  private String fechaDelAcontecimiento;
  private String contenidoMultimedia;
}
