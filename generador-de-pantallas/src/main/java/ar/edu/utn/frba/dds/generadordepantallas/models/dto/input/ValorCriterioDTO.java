package ar.edu.utn.frba.dds.generadordepantallas.models.dto.input;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ValorCriterioDTO {
    private Long id;
    private String nombre;   // "fecha_desde"
    private String etiqueta; // "Fecha de Inicio"
    private String tipo;     // "DATE", "TEXT", "NUMBER"
}