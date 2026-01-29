package ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Solicitud;

import ar.edu.utn.frba.dds.fuentedinamicaservice.models.dtos.input.ModificacionesDTO;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import java.util.ArrayList;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor

@Entity
@Table(name="hecho_modificado")
public class HechoModificado {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="titulo")
    private String titulo;

    @Column(name="descripcion")
    private String descripcion;

    @Column(name="categoria")
    private String categoria;

    @Column(name="latitud")
    private Double latitud;

    @Column(name="longitud")
    private Double longitud;

    @Column(name="fechaDelAcontecimiento")
    private String fechaDelAcontecimiento;

    //TODO: revisar forma de persistencia en el diagrama, ahora guardamos los nombres de los archivos
    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "id_hecho_modificado")
    private List<MultimediaSolicitud> contenidoMultimedia;

    @Column(name="id_usuario")
    private Long id_usuario;


    public HechoModificado(ModificacionesDTO dto){

        this.descripcion=dto.getDescripcion();
        this.categoria=dto.getCategoria();
        this.latitud=dto.getLatitud();
        this.longitud=dto.getLongitud();
        this.fechaDelAcontecimiento=dto.getFechaDelAcontecimiento();
        this.titulo=dto.getTitulo();
        this.contenidoMultimedia = new ArrayList<>();
    }


}
