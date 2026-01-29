package ar.edu.utn.frba.dds.generadordepantallas.models.dto.input.auth;

import lombok.Data;

@Data
public class RegisterResponse {
  private String message;
  private RolesPermisosDTO usuario;
}