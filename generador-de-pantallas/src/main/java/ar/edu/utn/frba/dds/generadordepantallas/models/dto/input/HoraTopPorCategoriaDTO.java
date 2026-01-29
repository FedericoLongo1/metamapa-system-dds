package ar.edu.utn.frba.dds.generadordepantallas.models.dto.input;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class HoraTopPorCategoriaDTO {
    private String categoria;
    private Integer horaDelDia;
    private Long cantidad;
}
