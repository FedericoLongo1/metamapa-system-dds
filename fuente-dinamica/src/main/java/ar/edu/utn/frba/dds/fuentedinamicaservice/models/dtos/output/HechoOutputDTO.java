package ar.edu.utn.frba.dds.fuentedinamicaservice.models.dtos.output;

import ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Info.Etiqueta;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Info.Hecho;
import java.util.List;

import ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Info.MultimediaHecho;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder

public class HechoOutputDTO {
  private Long id;
  private String titulo;
  private String descripcion;
  private String categoria;
  private Double latitud;
  private Double longitud;
  private String fechaDelAcontecimiento;
  private String fechaDeCarga;
  private String fechaDeModificacion;
  private List<String> contenidoMultimedia;
  private List<String> etiquetas;
  private String estadoRevision;
  private Boolean vigente;
  private SugerenciasDTO sugerencias;


  public static HechoOutputDTO of(Hecho unHecho) {
    SugerenciasDTO sugerenciaDTO = unHecho.getSugerencias() != null
            ? SugerenciasDTO.of(unHecho.getSugerencias()) // Si NO es null, lo mapeamos
            : null; // Si ES null, asignamos null directamente

    return builder()
        .id(unHecho.getId())
        .titulo(unHecho.getTitulo())
        .descripcion(unHecho.getDescripcion())
        .categoria(unHecho.getCategoria().getNombre())
        .latitud(unHecho.getLugarDelAcontecimiento().getLatitud())
        .longitud(unHecho.getLugarDelAcontecimiento().getLongitud())
        .fechaDelAcontecimiento(unHecho.getFechaDelAcontecimiento().toString())
        .fechaDeCarga(unHecho.getFechaDeCarga().toString())
        .fechaDeModificacion(unHecho.getFechaDeModificacion().toString())
        .contenidoMultimedia(unHecho.getContenidoMultimedia().stream().map(MultimediaHecho::getPath).toList())
        .etiquetas(unHecho.getEtiquetas().stream().map(Etiqueta::getNombreEtiqueta).toList())
        .estadoRevision(unHecho.getEstadoRevision().toString())
        .vigente(unHecho.getVigente())
        .sugerencias(sugerenciaDTO)
        .build();
  }
}
