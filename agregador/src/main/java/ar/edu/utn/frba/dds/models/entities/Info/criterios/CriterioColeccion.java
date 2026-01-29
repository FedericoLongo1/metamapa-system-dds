package ar.edu.utn.frba.dds.models.entities.Info.criterios;

import ar.edu.utn.frba.dds.models.entities.Info.Criterio;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
@Getter
@Setter
@NoArgsConstructor
@Entity
public class CriterioColeccion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // La plantilla de Criterio que eligió el usuario
    @ManyToOne
    private Criterio criterio;

    // Las respuestas que el usuario cargó
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "criterio_coleccion_id")
    private List<Respuesta> respuestas;

    // Getters y Setters
}