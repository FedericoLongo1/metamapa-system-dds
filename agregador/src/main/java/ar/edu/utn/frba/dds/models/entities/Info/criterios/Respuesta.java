package ar.edu.utn.frba.dds.models.entities.Info.criterios;


import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@NoArgsConstructor

public class Respuesta {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private ValorCriterio valorCriterio;

    // El valor que ingresó el usuario
    private String respuesta;
}