package ar.edu.utn.frba.dds.generadordepantallas.models.dto.input;

import lombok.Data;

@Data
public class ActualizarColeccionDTO {
    private String handle;
    private ColeccionInputDTO nuevaColeccion;
}