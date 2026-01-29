package ar.edu.utn.frba.dds.fuenteproxyservice.models.dtos.external.metamap;

import lombok.Data;

@Data
public class LugarDTO {
    private Double latitud;
    private Double longitud;
    private String pais;
    private String barrio;
}
