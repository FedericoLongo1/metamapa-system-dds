package ar.edu.utn.frba.dds.generadordepantallas.models.dto.input;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@AllArgsConstructor
@Getter
@Setter

public class SolicitudDeEliminacionDTO {
    private HechoDTO hecho;
    private Long id;
    private String fuenteExterna;
    private String motivo;
    private String estado;
}
