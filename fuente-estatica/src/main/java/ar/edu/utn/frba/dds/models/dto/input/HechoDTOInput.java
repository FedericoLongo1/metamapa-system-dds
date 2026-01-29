package ar.edu.utn.frba.dds.models.dto.input;

import lombok.Data;

import java.time.LocalDate;

@Data
public class HechoDTOInput {
    private String titulo;
    private String descripcion;
    private String categoria;
    private Double latitud;
    private Double longitud;
    private LocalDate fecha;
}
