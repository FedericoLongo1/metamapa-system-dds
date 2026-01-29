package ar.edu.utn.frba.dds.models.dto.output;

import ar.edu.utn.frba.dds.models.entities.Solicitud.SolicitudDeEliminacion;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SolicitudDeEliminacionOutputDTO {
    private HechoDTO hecho;
    private Long id;
    private String fuenteExterna;
    private String motivo;
    private String estado;

    static public SolicitudDeEliminacionOutputDTO of(SolicitudDeEliminacion solicitudDeEliminacion) {
        return SolicitudDeEliminacionOutputDTO.builder()
                .hecho(HechoDTO.of(solicitudDeEliminacion.getHecho()))
                .fuenteExterna(solicitudDeEliminacion.getHecho().getFuenteExterna())
                .motivo(solicitudDeEliminacion.getMotivo().getContenido())
            .estado(solicitudDeEliminacion.getEstadoActual().getEstado().toString())
                .id(solicitudDeEliminacion.getId())
                .build();
    }


}
