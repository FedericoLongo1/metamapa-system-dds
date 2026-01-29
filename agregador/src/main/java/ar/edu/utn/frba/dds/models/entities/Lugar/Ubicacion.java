package ar.edu.utn.frba.dds.models.entities.Lugar;

import jakarta.persistence.Embeddable;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor

@Embeddable
public class Ubicacion {

    public Ubicacion(Double latitud, Double longitud){
        this.latitud = latitud;
        this.longitud = longitud;
    }

    private Double latitud;
    private Double longitud;

    @ManyToOne
    @JoinColumn(name = "id_localidad", referencedColumnName = "id")
    private Localidad localidad;
}
