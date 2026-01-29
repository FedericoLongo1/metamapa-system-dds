package ar.edu.utn.frba.dds.generadordepantallas.models.dto.input;

import lombok.*;

import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ColeccionDTO {
    private String handle;
    private String titulo;
    private String descripcion;
    private List<Long> fuentes;
    private String consenso;
    private List<Long> criterios;
    private List<HechoDTO> hechos;
    private String portada;
}
