package ar.edu.utn.frba.dds.auth.models.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrearUsuarioDTO {
  private String nombre;
  private String apellido;
  private String email;
  private String contrasenia;
  private String confirmacionContrasenia;
}
