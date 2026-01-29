package ar.edu.utn.frba.dds.fuenteproxyservice.models.dtos;

import ar.edu.utn.frba.dds.fuenteproxyservice.models.dtos.external.metamap.MetamapColeccionDTO;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ColeccionOutputDTO {
    private String handle;
    private String titulo;
    private String descripcion;

    static public ColeccionOutputDTO metamapColeccionDTO(MetamapColeccionDTO metamapColeccionDTO){
        return ColeccionOutputDTO.builder()
                .handle(metamapColeccionDTO.getHandle())
                .titulo(metamapColeccionDTO.getTitulo())
                .descripcion(metamapColeccionDTO.getDescripcion())
                .build();
    }
}
