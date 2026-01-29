package ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Info;

import ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Lugar.Ubicacion;

import jakarta.persistence.FetchType;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Solicitud.EstadoRevision;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Solicitud.SugerenciaRevision;
import jakarta.persistence.*;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
@Builder

@Entity
@Table(name="hecho")
public class Hecho {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name="titulo")
  private String titulo;

  @Column(name="descripcion")
  private String descripcion;

  @ManyToOne(fetch = FetchType.EAGER)
  @JoinColumn(name="id_categoria", referencedColumnName = "id")
  private Categoria categoria;

  @OneToOne(cascade = CascadeType.ALL)
  @JoinColumn(name="id_lugar", referencedColumnName = "id")
  private Ubicacion lugarDelAcontecimiento;

  @Column(name="fechaDelAcontecimiento")
  private LocalDateTime fechaDelAcontecimiento;

  @Column(name="fechaDeCarga")
  private LocalDateTime fechaDeCarga;

  @Column(name="fechaDeModificacion")
  private LocalDateTime fechaDeModificacion;

  @OneToMany(cascade = CascadeType.ALL)
  @JoinColumn(name = "id_hecho")
  private List<MultimediaHecho> contenidoMultimedia;

  @OneToMany
  @JoinColumn(name = "hecho_id")
  private Set<Etiqueta> etiquetas;

  @Column(name="vigente")
  private Boolean vigente;

  @Enumerated(EnumType.STRING)
  private EstadoRevision estadoRevision;

  @Column(name="id_contribuyente")
  private Long idContribuyente;

  @OneToOne(cascade = CascadeType.PERSIST)
  @JoinColumn(name="id_sugerencia", referencedColumnName = "id")
  private SugerenciaRevision sugerencias;


  public Hecho (){
  this.contenidoMultimedia = new ArrayList<>();
  }

  public void cambiarVigencia(Boolean estado) {
    this.setVigente(estado);
  }

  public static Hecho of(String titulo, String descripcion, String categoria, Double latitud, Double longitud, LocalDateTime fecha) {
    Ubicacion lugar = new Ubicacion(latitud,longitud);
    return builder()
        .titulo(titulo)
        .descripcion(descripcion)
        .categoria(new Categoria(categoria))
        .lugarDelAcontecimiento(lugar)
        .fechaDelAcontecimiento(fecha)
        .estadoRevision(EstadoRevision.PENDIENTE)
        .fechaDeCarga(LocalDateTime.now())
        .contenidoMultimedia(new ArrayList<>())
        .sugerencias(null)
        .vigente(true)
        .build();
  }

  public void agregarMultimedia(List<MultimediaHecho> paths){
    this.contenidoMultimedia.addAll(paths);
  }


  public void reinciarMultimedia(){
    this.contenidoMultimedia.clear();
  }
  public boolean puedeSerModificado(Integer limiteDias){
    return !this.estadoRevision.equals(EstadoRevision.RECHAZADO) || !(Duration.between(this.fechaDeCarga, LocalDateTime.now()).toDays() > limiteDias);
  }
}


