package ar.edu.utn.frba.dds.models.dto.output;

import ar.edu.utn.frba.dds.models.entities.Info.Etiqueta;
import ar.edu.utn.frba.dds.models.entities.Info.Hecho;
import ar.edu.utn.frba.dds.models.entities.Multimedia.Multimedia;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;

@Getter
@Setter
@Builder
@Data
public class HechoDTO {
  private Long id;
  private String titulo;
  private String descripcion;
  private String categoria;
  private String lugarDelAcontecimiento;
  private Double latitud;
  private Double longitud;
  private LocalDateTime fechaDelAcontecimiento;
  private List<String> contenidoMultimedia;
  private List<String> etiquetas;
  private Boolean vigente;

  //este objeto lo uso solo a modo de conjunto de datos

  public static HechoDTO of(Hecho hecho){
    String lugar;

    if (hecho.getLugarDelAcontecimiento().getLocalidad() != null){
      lugar = hecho.getLugarDelAcontecimiento().getLocalidad().getNombre() + ", " + hecho.getLugarDelAcontecimiento().getLocalidad().getProvincia().getNombre();
    } else {
      lugar = hecho.getLugarDelAcontecimiento().getLatitud() + ", " + hecho.getLugarDelAcontecimiento().getLongitud();
    }

    return builder()
        .id(hecho.getId())
        .titulo(hecho.getTitulo())
        .descripcion(hecho.getDescripcion())
        .categoria(hecho.getCategoria().getNombre())
        .lugarDelAcontecimiento(lugar)
        .latitud(hecho.getLugarDelAcontecimiento().getLatitud())
        .longitud(hecho.getLugarDelAcontecimiento().getLongitud())
        .fechaDelAcontecimiento(hecho.getFechaDelAcontecimiento())
        .contenidoMultimedia(hecho.getContenidoMultimedia().stream().map(Multimedia::getPath).toList())
        .etiquetas(hecho.getEtiquetas().stream().map(Etiqueta::getNombreEtiqueta).toList())
        .vigente(hecho.getVigente())
        .build();
  }

  public static HechoDTO of(HashMap<String, String> parametros){ // Este es el que van a usar los visualizadores para filtrar
    if((String) parametros.get("Fecha del hecho") != null){
      return builder()
          .titulo((String) parametros.get("Título"))
          .descripcion((String) parametros.get("Descripción"))
          .categoria((String) (parametros.get("Categoría")))
          .fechaDelAcontecimiento(LocalDateTime.parse((String) parametros.get("Fecha del hecho"), DateTimeFormatter.ofPattern("dd/MM/yyyy")))
          .build();
    }
    return builder()
        .titulo((String) parametros.get("Título"))
        .descripcion((String) parametros.get("Descripción"))
        .categoria((String)(parametros.get("Categoría")))
        .build();
  }

}
