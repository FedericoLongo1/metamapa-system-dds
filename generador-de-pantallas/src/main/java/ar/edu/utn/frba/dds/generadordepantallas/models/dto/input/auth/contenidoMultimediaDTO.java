package ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.auth;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class contenidoMultimediaDTO {
  private Long id;
  private String path;
  // si el agregador manda más campos, los agregás acá
}
