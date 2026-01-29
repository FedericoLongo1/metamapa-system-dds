package ar.edu.utn.frba.dds.generadordepantallas.models.dto.input;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonIgnore;
import org.springframework.web.multipart.MultipartFile;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class modificacionesHechoDTO {

  private String titulo;
  private String descripcion;
  private String categoria;
  private Long id_usuario;
  private Double latitud;
  private Double longitud;
  private String fechaDelAcontecimiento;
  private List<String> etiquetas;

  @JsonIgnore
  private List<MultipartFile> multimedia;




}




