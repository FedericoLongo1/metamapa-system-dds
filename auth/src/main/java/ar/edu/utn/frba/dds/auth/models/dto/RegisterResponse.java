package ar.edu.utn.frba.dds.auth.models.dto;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class RegisterResponse {
  private String message;
  private RolesPermisosDTO usuario;
}
