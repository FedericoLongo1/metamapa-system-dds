package ar.edu.utn.frba.dds.fuenteproxyservice.models.dtos.external.metamap;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class MetamapHechoDTO {
    private Long id;
    private String titulo;
    private String descripcion;
    private String categoria;
    private LugarDTO lugar;
    private LocalDate fecha_acontecimiento;
    private LocalDate fecha_reporte;
    private LocalDateTime fecha_modificacion;
}
