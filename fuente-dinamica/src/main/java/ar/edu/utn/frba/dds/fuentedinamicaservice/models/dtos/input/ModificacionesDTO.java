package ar.edu.utn.frba.dds.fuentedinamicaservice.models.dtos.input;


import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.util.List;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class ModificacionesDTO {

  private Long id;

  private String titulo;

  private String descripcion;

  private String categoria;

  private Double latitud;

  private Double longitud;

  private String fechaDelAcontecimiento;

  private Long id_usuario;
}
