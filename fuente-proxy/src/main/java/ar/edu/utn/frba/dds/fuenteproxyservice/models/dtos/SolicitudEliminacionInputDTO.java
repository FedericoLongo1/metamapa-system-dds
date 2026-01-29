package ar.edu.utn.frba.dds.fuenteproxyservice.models.dtos;

import lombok.Data;

@Data
public class SolicitudEliminacionInputDTO {
    private String motivo;
    private Long idHecho;
    private String fuenteExterna;
}
