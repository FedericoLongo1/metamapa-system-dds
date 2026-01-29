package ar.edu.utn.frba.dds.generadordepantallas.models.dto.input;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SolicitudDeModificacionDTO {
    private Long id;
    private HechoDTO hecho;
    private String fechaDeGeneracion;
    private String estado;
    private Long idAdministrador;
    private HechoModificado cambios;



}
