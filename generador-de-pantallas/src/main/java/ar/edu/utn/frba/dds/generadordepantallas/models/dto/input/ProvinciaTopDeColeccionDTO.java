package ar.edu.utn.frba.dds.generadordepantallas.models.dto.input;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ProvinciaTopDeColeccionDTO {
    private String coleccionHandle;
    private String provincia;
    private Long cantidad;
}
