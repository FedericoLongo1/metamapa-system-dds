package ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Solicitud;

import ar.edu.utn.frba.dds.fuentedinamicaservice.models.dtos.output.SugerenciasDTO;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter

@Entity
@Table(name="sugerencia")
public class SugerenciaRevision {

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

  public static SugerenciaRevision of(SugerenciasDTO sugerencia){
    return SugerenciaRevision.builder()
        .titulo(sugerencia.getTitulo())
        .descripcion(sugerencia.getDescripcion())
        .categoria(sugerencia.getCategoria())
        .ubicacion(sugerencia.getUbicacion())
        .fechaDelAcontecimiento(sugerencia.getFechaDelAcontecimiento())
        .contenidoMultimedia(sugerencia.getContenidoMultimedia())
        .build();
  }
}
