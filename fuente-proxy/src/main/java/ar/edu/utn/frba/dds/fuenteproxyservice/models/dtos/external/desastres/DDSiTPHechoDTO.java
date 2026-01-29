package ar.edu.utn.frba.dds.fuenteproxyservice.models.dtos.external.desastres;

import lombok.Data;

import java.time.LocalDateTime;


@Data
public class DDSiTPHechoDTO {
    private Long id;
    private String titulo;
    private String descripcion;
    private String categoria;
    private Double latitud;
    private Double longitud;
    private LocalDateTime fecha_hecho;
    private LocalDateTime created_at;
    private LocalDateTime updated_at;
}

