package ar.edu.utn.frba.dds.auth.models.dto;

import ar.edu.utn.frba.dds.auth.models.entities.Permiso;
import ar.edu.utn.frba.dds.auth.models.entities.Rol;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RolesPermisosDTO {
  private Long id;
  private String nombre;
  private String apellido;
  private String email;
  private Rol rol;
  private Set<Permiso> permisos;
}