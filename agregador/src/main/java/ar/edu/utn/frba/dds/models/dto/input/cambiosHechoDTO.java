package ar.edu.utn.frba.dds.models.dto.input;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
@AllArgsConstructor
public class cambiosHechoDTO {
  private String titulo;
  private String descripcion;
  private String categoria;
  private Long id_usuario;
  private Double latitud;
  private Double longitud;
  private String fechaDelAcontecimiento;
  private List<String> etiquetas;
}
