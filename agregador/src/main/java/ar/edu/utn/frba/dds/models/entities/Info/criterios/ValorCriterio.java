package ar.edu.utn.frba.dds.models.entities.Info.criterios;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@NoArgsConstructor
public class ValorCriterio {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre; // ej: "fecha_desde", "nombre_producto"
    private String etiqueta; // ej: "Fecha de Inicio", "Nombre del Producto"

    @Enumerated(EnumType.STRING)
    private TipoValor tipo;


    public ValorCriterio(String nombre, String etiqueta, TipoValor tipo) {
        this.nombre = nombre;
        this.etiqueta = etiqueta;
        this.tipo = tipo;
    }
}