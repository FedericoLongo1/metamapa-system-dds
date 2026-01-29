package ar.edu.utn.frba.dds.models.entities.Info;

import ar.edu.utn.frba.dds.models.dto.input.HechoFuenteDinamicaDTO;
import ar.edu.utn.frba.dds.models.dto.input.HechoFuenteProxyDTO;
import ar.edu.utn.frba.dds.models.entities.Fuente.Fuente;
import ar.edu.utn.frba.dds.models.entities.Lugar.Ubicacion;
import ar.edu.utn.frba.dds.models.entities.Multimedia.Multimedia;
import ar.edu.utn.frba.dds.models.dto.input.HechoFuenteEstaticaDTO;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Getter
@Setter
@Builder
@AllArgsConstructor

@Entity
@Table(name="hecho")

public class Hecho {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "id_origen")
  private Long idOrigen;

  @Column(name="titulo")
  private String titulo;

  @Column(name="descripcion", columnDefinition = "TEXT")
  private String descripcion;

  @ManyToOne(cascade = CascadeType.PERSIST)
  @JoinColumn(name="id_categoria", referencedColumnName = "id")
  private Categoria categoria;

  @Embedded
  private Ubicacion lugarDelAcontecimiento;

  @Column(name="fechaDelAcontecimiento")
  private LocalDateTime fechaDelAcontecimiento;

  @Column(name="fechaDeCarga")
  private LocalDateTime fechaDeCarga;

  @Column(name="fechaDeModificacion")
  private LocalDateTime fechaDeModificacion;

  @OneToMany(mappedBy = "hecho", cascade = CascadeType.ALL)
  @JsonManagedReference
  private List<Multimedia> contenidoMultimedia = List.of();

  @ManyToOne
  @JoinColumn(name="id_fuente", referencedColumnName = "id")
  @JsonBackReference
  private Fuente fuente;

  @Column(name = "fuenteExterna")
  private String fuenteExterna;

  @Column(name = "nombreArchivo")
  private String nombreArchivo;

  //TODO: agregar etiquetas a todas la fuentes

 @OneToMany
 @JoinColumn(name = "hecho_id")
  private Set<Etiqueta> etiquetas;

  @Column(name = "vigencia")
  private Boolean vigente;

    public Hecho(){
      this.categoria = new Categoria("");
      this.etiquetas = new HashSet<>();
      this.vigente = true;
    }

  public static Hecho of(HechoFuenteEstaticaDTO dto){
      Ubicacion lugar = new Ubicacion(dto.getLatitud(), dto.getLongitud());
    return builder()
        .idOrigen(dto.getId())
        .titulo(dto.getTitulo())
        .descripcion(dto.getDescripcion())
        .categoria(new Categoria(dto.getCategoria()))
        .lugarDelAcontecimiento(lugar)
        .nombreArchivo(dto.getNombreArchivo())
        .fechaDelAcontecimiento(dto.getFechaDelAcontecimiento())
        .fechaDeCarga(LocalDateTime.now())
        .contenidoMultimedia(new ArrayList<>())
        .etiquetas(new HashSet<>()) //no se si instanciarlo segun el origen o siempre instanciarlo y manejar el filtro sabiendo que puede ser null
        .vigente(dto.getVigente())
        .fuenteExterna("")
        .build();
  }

    public static Hecho of(HechoFuenteDinamicaDTO dto){
        Ubicacion lugar = new Ubicacion(dto.getLatitud(), dto.getLongitud());
        return builder()
                .idOrigen(dto.getId())
                .titulo(dto.getTitulo())
                .descripcion(dto.getDescripcion())
                .categoria(new Categoria(dto.getCategoria()))
                .lugarDelAcontecimiento(lugar)
                .nombreArchivo("")
                .fechaDelAcontecimiento(dto.getFechaDelAcontecimiento())
                .fechaDeCarga(dto.getFechaDeCarga())
                .fechaDeModificacion(dto.getFechaDeModificacion())
                .contenidoMultimedia(new ArrayList<>())
                .etiquetas(new HashSet<>())
                .vigente(dto.getVigente())
                .fuenteExterna("")
                .build();
    }


    public static Hecho of(HechoFuenteProxyDTO dto){
    Ubicacion lugar = new Ubicacion(dto.getLongitud(),dto.getLatitud());
    return builder()
        .idOrigen(dto.getId())
        .titulo(dto.getTitulo())
        .descripcion(dto.getDescripcion())
        .categoria(new Categoria(dto.getCategoria()))
        .lugarDelAcontecimiento(lugar)
        .nombreArchivo("")
        .fechaDelAcontecimiento(dto.getFechaDelAcontecimiento())
        .fechaDeCarga(dto.getFechaDeCarga())
        .fechaDeModificacion(dto.getFechaDeModificacion())
        .contenidoMultimedia(new ArrayList<>())
        .etiquetas(new HashSet<>()) //no se si instanciarlo segun el origen o siempre instanciarlo y manejar el filtro sabiendo que puede ser null
        .vigente(dto.getVigente())
        .fuenteExterna(dto.getFuenteExterna())
        .build();
  }

    public static Hecho of(Long idOrigen,String titulo, String descripcion, String categoria, Double latitud, Double longitud, LocalDateTime fecha, Fuente unaFuente){
        Ubicacion lugar = new Ubicacion(latitud,longitud);
        return builder()
                .idOrigen(idOrigen)
                .titulo(titulo)
                .descripcion(descripcion)
                .categoria(new Categoria(categoria))
                .lugarDelAcontecimiento(lugar)
                .fechaDelAcontecimiento(fecha)
                .fuente(unaFuente)
            .fechaDeCarga(LocalDateTime.now())
            .contenidoMultimedia(new ArrayList<>())
            .etiquetas(new HashSet<>()) //no se si instanciarlo segun el origen o siempre instanciarlo y manejar el filtro sabiendo que puede ser null
                .vigente(true)
                .build();
    }
/*
    public static Hecho cargarHechoManual(String titulo, String descripcion, String categoria, Double latitud, Double longitud, String fecha){
        return Hecho.of(titulo,descripcion,categoria,latitud,longitud, LocalDate.parse(fecha, DateTimeFormatter.ofPattern("dd/mm/yyyy")), Origen.MANUAL);
    }

    public static Hecho cargarHechoContribuyente(String titulo, String descripcion, String categoria, Double latitud, Double longitud, String fecha){
        return Hecho.of(titulo,descripcion,categoria,latitud,longitud, LocalDate.parse(fecha, DateTimeFormatter.ofPattern("dd/mm/yyyy")), Origen.CONTRIBUYENTE);
    }
*/
  public void cambiarVigencia(Boolean estado){
    this.setVigente(estado);
  }
  public boolean estaVigente(){
        return this.getVigente();
  }

  public void agregarEtiqueta(List<Etiqueta> etiquetasNuevas){
      this.etiquetas.addAll(etiquetasNuevas);
  }

}


