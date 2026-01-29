package ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Solicitud;

import ar.edu.utn.frba.dds.fuentedinamicaservice.models.dtos.output.SugerenciasDTO;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;

@Builder
@AllArgsConstructor
@NoArgsConstructor

//TODO: Separar esta sugerencia en el caso de uso de soli de mod y la revisión del hecho

@Entity
@Table(name="sugerenciaSolicitud")
public class SugerenciaSolicitud {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name="titulo")
  private String titulo;

  @Column(name="descripcion")
  private String descripcion;

  @Column(name="categoria")
  private String categoria;

  @Column(name="ubicacion")
  private String ubicacion;

  @Column(name="fechaDelAcontecimiento")
  private String fechaDelAcontecimiento;

  @Column(name="multimedia")
  private String contenidoMultimedia;

  public static SugerenciaSolicitud of(SugerenciasDTO sugerencia){
    return SugerenciaSolicitud.builder()
        .titulo(sugerencia.getTitulo())
        .descripcion(sugerencia.getDescripcion())
        .categoria(sugerencia.getCategoria())
        .ubicacion(sugerencia.getUbicacion())
        .fechaDelAcontecimiento(sugerencia.getFechaDelAcontecimiento())
        .contenidoMultimedia(sugerencia.getContenidoMultimedia())
        .build();
  }
}
