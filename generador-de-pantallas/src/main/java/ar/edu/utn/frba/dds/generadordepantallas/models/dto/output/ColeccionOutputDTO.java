package ar.edu.utn.frba.dds.generadordepantallas.models.dto.output;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


@Data
@NoArgsConstructor
public class ColeccionOutputDTO {
    private String handle;
    private String titulo;
    private String descripcion;
    private List<CriterioColeccionOutputDTO> criteriosDePertenencia;
    private List<Long> fuentes;
    private String nombreAlgoritmo;
}