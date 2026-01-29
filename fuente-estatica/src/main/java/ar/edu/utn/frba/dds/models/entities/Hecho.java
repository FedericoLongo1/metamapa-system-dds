package ar.edu.utn.frba.dds.models.entities;

import ar.edu.utn.frba.dds.converters.ArchivoConverter;
import ar.edu.utn.frba.dds.models.dto.input.HechoDTOInput;
import ar.edu.utn.frba.dds.models.entities.archivos.Archivo;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

@Getter
@Setter
@Builder
@AllArgsConstructor

@Entity
@Table(name = "hecho")
public class Hecho {
  //Basandonos en el formato de los CSV, puede sufrir alteraciones en futuras entrega
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "titulo")
    private String titulo;

  @Column(name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;

  @Column(name = "categoria")
    private String categoria;

  @Column(name = "latitud")
    private Double latitud;

  @Column(name = "longitud")
    private Double longitud;

  @Column(name = "fechaDelAcontecimiento")
    private LocalDateTime fechaDelAcontecimiento;

  @Column(name = "fechaDeCarga")
    private LocalDateTime fechaDeCarga;

  @Column(name = "fechaDeModificacion")
    private LocalDateTime fechaDeModificacion;

  @Column(name = "vigente")
    private Boolean vigente;

  @Convert(converter = ArchivoConverter.class)
    private Archivo archivo;

    public Hecho(){
             this.vigente = true;
             this.fechaDeCarga = LocalDateTime.now();
    }

    public static Hecho of(HechoDTOInput hecho) {
        return builder()
                .titulo(hecho.getTitulo())
                .descripcion(hecho.getDescripcion())
                .categoria(hecho.getCategoria())
                .latitud(hecho.getLatitud())
                .longitud(hecho.getLongitud())
                .fechaDelAcontecimiento(hecho.getFecha().atTime(LocalTime.now())) // <- esta es la corrección
                .fechaDeCarga(LocalDate.now().atTime(LocalTime.now()))
                .vigente(true)
                .build();
    }

    public static Hecho of(String titulo, String descripcion, String categoria, Double latitud, Double longitud, LocalDate fecha){
        return builder()
                .titulo(titulo)
                .descripcion(descripcion)
                .categoria(categoria)
                .latitud(latitud)
                .longitud(longitud)
                .fechaDelAcontecimiento(fecha.atTime(LocalTime.now()))
                .fechaDeCarga(LocalDate.now().atTime(LocalTime.now()))
                .vigente(true)
                .build();
    }

    public static Hecho cargarHechoManual(String titulo, String descripcion, String categoria, Double latitud, Double longitud, String fecha){
        return Hecho.of(titulo,descripcion,categoria,latitud,longitud, LocalDate.parse(fecha, DateTimeFormatter.ofPattern("dd/MM/yyyy")));
    }

  public void cambiarVigencia(Boolean estado){
    this.setVigente(estado);
  }

}


