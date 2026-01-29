package ar.edu.utn.frba.dds.generadordepantallas.models.dto.input;

import lombok.Data;

@Data
public class FiltroDTO {
    private String titulo;
    private String descripcion;
    private String categoria;
    private String fechaDesde;
    private String fechaHasta;
}
