package ar.edu.utn.frba.dds.fuentedinamicaservice.models.dtos.output;


import ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Info.Hecho;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Solicitud.HechoModificado;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Solicitud.SugerenciaRevision;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Solicitud.SugerenciaSolicitud;
import lombok.Builder;
import lombok.Data;


@Data
@Builder
public class SugerenciasDTO {
  private String titulo;
  private String descripcion;
  private String categoria;
  private String ubicacion;
  private String fechaDelAcontecimiento;
  private String contenidoMultimedia;

  public static SugerenciasDTO of(SugerenciaRevision sugerencia){
    return builder()
            .titulo(sugerencia.getTitulo())
            .descripcion(sugerencia.getDescripcion())
            .categoria(sugerencia.getCategoria())
            .ubicacion(sugerencia.getUbicacion())
            .fechaDelAcontecimiento(sugerencia.getFechaDelAcontecimiento())
            .contenidoMultimedia(sugerencia.getContenidoMultimedia())
            .build();
  }
}
