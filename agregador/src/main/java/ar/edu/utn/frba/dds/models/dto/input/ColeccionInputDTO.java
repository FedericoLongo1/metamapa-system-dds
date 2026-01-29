package ar.edu.utn.frba.dds.models.dto.input;

import lombok.Data;

import java.util.List;

@Data
public class ColeccionInputDTO {
    private String titulo;
    private String descripcion;
    private String nombreAlgoritmo;
    private List<Long> fuentes;
    private List<CriterioConfigInputDTO> criterios; //
}