package ar.edu.utn.frba.dds.fuenteproxyservice.models.dtos.external.metamap;


import lombok.Data;

@Data
public class MetamapColeccionDTO {
    private String handle;
    //private List<CriterioDTO> criteriosDePertenencia;
    private String titulo;
    private String descripcion;
    //TODO ¿qué expone la colección sobre los hechos, los ids, endpoint de cada hecho?
    //private List<HechoDTO> hechos;
}
