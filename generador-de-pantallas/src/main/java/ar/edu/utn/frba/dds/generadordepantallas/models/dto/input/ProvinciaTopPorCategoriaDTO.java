package ar.edu.utn.frba.dds.generadordepantallas.models.dto.input;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ProvinciaTopPorCategoriaDTO {
    private String categoria;
    private String provincia;
    private Long cantidad;
}
