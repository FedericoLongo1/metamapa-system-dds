package ar.edu.utn.frba.dds.generadordepantallas.models.dto.input;


import ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.auth.contenidoMultimediaDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.List;

@Data
@AllArgsConstructor

public class HechoModificado {
    private Long id;
    private String titulo;
    private String descripcion;
    private String categoria;
    private Double latitud;
    private Double longitud;
    private String fechaDelAcontecimiento;
    private List<contenidoMultimediaDTO> contenidoMultimedia;
    private Long id_usuario;
}
