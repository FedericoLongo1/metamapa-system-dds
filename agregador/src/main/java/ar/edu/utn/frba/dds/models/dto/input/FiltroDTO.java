package ar.edu.utn.frba.dds.models.dto.input;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FiltroDTO {
  private String titulo;
  private String descripcion;
  private String categoria;
  private String fechaDelAcontecimiento;
  private String fechaDesde;
  private String fechaHasta;
}
