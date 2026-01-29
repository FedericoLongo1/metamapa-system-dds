package ar.edu.utn.frba.dds.fuentedinamicaservice.models.dtos.input;

import java.util.List;
import java.util.Set;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class HechoInputDTO {
  private String titulo;
  private String descripcion;
  private String categoria;
  private Double latitud;
  private Double longitud;
  private String fechaDelAcontecimiento;
  private Long id_usuario;
  private Set<String> etiquetas;
  private List<MultipartFile> multimedia;

/*
  public static HechoDTOInput of(String titulo, String descripcion, String categoria, Double latitud, Double longitud, LocalDate fecha, Integer id_usuario) {
    Lugar lugar = new Lugar(latitud,longitud);
    return builder()
        .titulo(titulo)
        .descripcion(descripcion)
        .categoria(categoria)
        .latitud(latitud)
        .longitud(longitud)
        .fechaDelAcontecimiento(fecha)
        .contenidoMultimedia(new ArrayList<>())
        .etiquetas(new HashSet<>()) //no se si instanciarlo segun el origen o siempre instanciarlo y manejar el filtro sabiendo que puede ser null
        .id_usuario(id_usuario)
        .build();
  }
  */
}


