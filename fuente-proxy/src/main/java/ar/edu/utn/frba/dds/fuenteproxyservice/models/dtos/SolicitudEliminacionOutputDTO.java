package ar.edu.utn.frba.dds.fuenteproxyservice.models.dtos;

import ar.edu.utn.frba.dds.fuenteproxyservice.models.dtos.external.metamap.MetamapSolicitudEliminacionDTO;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SolicitudEliminacionOutputDTO {
    private Long id;
    private String motivo;
    private Long idHecho;
    //Se puede agregar la fecha de creacion, etc.

    static public SolicitudEliminacionOutputDTO metamapSolicitudTo(MetamapSolicitudEliminacionDTO metamapSolicitudEliminacionDTO) {
        return SolicitudEliminacionOutputDTO.builder()
                .idHecho(metamapSolicitudEliminacionDTO.getIdHecho())
                .motivo(metamapSolicitudEliminacionDTO.getMotivo())
                .build();
    }
}
