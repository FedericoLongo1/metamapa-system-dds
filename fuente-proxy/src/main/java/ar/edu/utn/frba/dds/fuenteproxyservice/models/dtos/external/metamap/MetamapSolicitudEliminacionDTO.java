package ar.edu.utn.frba.dds.fuenteproxyservice.models.dtos.external.metamap;

import lombok.Data;

@Data
public class MetamapSolicitudEliminacionDTO {
    private Long id;
    private String estadoActual;
    private String motivo;
    private Long idHecho;
}
