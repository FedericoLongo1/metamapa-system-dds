package ar.edu.utn.frba.dds.generadordepantallas.models.dto.input;

import ar.edu.utn.frba.dds.generadordepantallas.models.dto.output.ColeccionOutputDTO;
import lombok.Builder;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
@Data
@Builder
/*
public class ColeccionInputDTO {
    private String titulo;
    private String descripcion;
    private List<Long> fuentes;
    private String nombreAlgoritmo;
    private List<Long> criteriosDePertenencia;

    static public ColeccionInputDTO of(ColeccionDTO coleccion) {
        return ColeccionInputDTO.builder()
                .titulo(coleccion.getTitulo())
                .descripcion(coleccion.getDescripcion())
                .fuentes(coleccion.getFuentes())
                .nombreAlgoritmo(coleccion.getConsenso())
                .criteriosDePertenencia(coleccion.getCriterios())
                .build();
    }
}
 */
public class ColeccionInputDTO {
    private String titulo;
    private String descripcion;
    private String nombreAlgoritmo; // <-- ¡Corregido!
    private List<Long> fuentes;
    private List<CriterioConfigInputDTO> criterios;
}