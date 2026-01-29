package ar.edu.utn.frba.dds.fuentedinamicaservice.models.dtos.output;

import ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Info.Hecho;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Solicitud.HechoModificado;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Solicitud.SolicitudDeModificacion;
import lombok.Builder;
import lombok.Data;

@Data
@Builder

public class SolicitudDeModificacionDTO {
  private Long id;
  private HechoOutputDTO hecho;
  private String fechaDeGeneracion;
  private String estado;
  private Long idAdministrador;
  private HechoModificado cambios;

  public static SolicitudDeModificacionDTO of(SolicitudDeModificacion solicitud){
    return builder()
            .id(solicitud.getId())
            .hecho(HechoOutputDTO.of(solicitud.getHecho()))
            .fechaDeGeneracion(solicitud.getFechaDeGeneracion().toString())
            .estado(solicitud.getEstado().toString())
            .idAdministrador(solicitud.getIdAdministrador())
            .cambios(solicitud.getCambios())
            .build();
  }
}
