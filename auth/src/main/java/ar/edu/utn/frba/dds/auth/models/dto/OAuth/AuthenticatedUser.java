package ar.edu.utn.frba.dds.auth.models.dto.OAuth;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AuthenticatedUser {
  private String email;
  private String nombre;
  private String apellido;
  private String provider_id;
}
