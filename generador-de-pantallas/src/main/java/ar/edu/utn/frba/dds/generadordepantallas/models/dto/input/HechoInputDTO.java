package ar.edu.utn.frba.dds.generadordepantallas.models.dto.input;

import lombok.Data;

import java.util.List;
import org.springframework.web.multipart.MultipartFile;

@Data
public class HechoInputDTO {
    private String titulo;
    private String descripcion;
    private String categoria;
    private Long id_usuario;
    private Double latitud;
    private Double longitud;
    private String fechaDelAcontecimiento;
    private List<String> etiquetas;
    //private List<MultipartFile> multimedia;
}
