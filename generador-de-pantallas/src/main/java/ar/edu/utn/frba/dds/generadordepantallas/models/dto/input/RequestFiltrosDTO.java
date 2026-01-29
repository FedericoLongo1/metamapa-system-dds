package ar.edu.utn.frba.dds.generadordepantallas.models.dto.input;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RequestFiltrosDTO {
    private String handle;
    private Boolean curado;
    private FiltroDTO filtros;
}
