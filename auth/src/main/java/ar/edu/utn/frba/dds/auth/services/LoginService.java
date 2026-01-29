package ar.edu.utn.frba.dds.auth.services;

import ar.edu.utn.frba.dds.auth.exceptions.NotFoundException;
import ar.edu.utn.frba.dds.auth.exceptions.UsuarioYaRegistrado;
import ar.edu.utn.frba.dds.auth.models.dto.CrearUsuarioDTO;
import ar.edu.utn.frba.dds.auth.models.dto.OAuth.AuthenticatedUser;
import ar.edu.utn.frba.dds.auth.models.dto.RegisterResponse;
import ar.edu.utn.frba.dds.auth.models.dto.RolesPermisosDTO;
import ar.edu.utn.frba.dds.auth.models.entities.Permiso;
import ar.edu.utn.frba.dds.auth.models.entities.Rol;
import ar.edu.utn.frba.dds.auth.models.entities.Usuario;
import ar.edu.utn.frba.dds.auth.models.repositories.UsuarioRepository;
import ar.edu.utn.frba.dds.auth.utils.JwtUtil;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.Optional;
import java.util.Set;

@Service
public class LoginService {
  private final UsuarioRepository usuariosRepository;
  private final BCryptPasswordEncoder passwordEncoder;

  public LoginService(UsuarioRepository usuariosRepository) {
    this.usuariosRepository = usuariosRepository;
    this.passwordEncoder = new BCryptPasswordEncoder();
  }

  public Usuario autenticarUsuario(String email, String password) {
    Optional<Usuario> usuarioOpt = usuariosRepository.findByEmail(email);

    if (usuarioOpt.isEmpty()) {
      throw new NotFoundException("Email", email);
    }

    Usuario usuario = usuarioOpt.get();

    // No encripta más la password porque deberia llegar encriptada
    if (!passwordEncoder.matches(password, usuario.getPassword())) {
      //TODO: El problema durante el registro es que cuando compara la contraseña almacenada con la que obtiene de las credenciales le da falso
      throw new NotFoundException("Contrasenia", password);
    }

    return usuario;
  }

  public RegisterResponse registrarUsuario(CrearUsuarioDTO nuevoUsuario) {
    Optional<Usuario> usuarioOpt = usuariosRepository.findByEmail(nuevoUsuario.getEmail());

    if (usuarioOpt.isPresent()) {
      //TODO: crear una excepcion para un mail ya registrado
      throw new UsuarioYaRegistrado("Este usuario ya se encuentra registrado");
    }

    Usuario usuario = Usuario.builder()
        .nombre(nuevoUsuario.getNombre())
        .apellido(nuevoUsuario.getApellido())
        .email(nuevoUsuario.getEmail())
        .password(passwordEncoder.encode(nuevoUsuario.getContrasenia()))
        .rol(Rol.CONTRIBUYENTE)
        .permisos(Set.of(Permiso.VER_HECHOS, Permiso.CARGAR_HECHOS, Permiso.SOLICITAR_ELIMINACION, Permiso.VER_SOLICITUDES))
        .build();

    usuariosRepository.save(usuario);

    RegisterResponse response = RegisterResponse.builder()
        .message("Registro exitoso")
        .usuario(RolesPermisosDTO.builder()
            .nombre(nuevoUsuario.getNombre())
            .apellido(nuevoUsuario.getApellido())
            .email(nuevoUsuario.getEmail())
            .rol(usuario.getRol())
            .permisos(usuario.getPermisos())
            .build())
        .build();

    return response;
  }

  public String generarAccessToken(String email) {
    return JwtUtil.generarAccessToken(email);
  }

  public String generarRefreshToken(String email) {
    return JwtUtil.generarRefreshToken(email);
  }

  public RolesPermisosDTO obtenerRolesYPermisosUsuario(String email) {
    Optional<Usuario> usuarioOpt = usuariosRepository.findByEmail(email);

    if (usuarioOpt.isEmpty()) {
      throw new NotFoundException("Email", email);
    }

    Usuario usuario = usuarioOpt.get();

    return RolesPermisosDTO.builder()
        .id(usuario.getId())
        .nombre(usuario.getNombre())
        .apellido(usuario.getApellido())
        .email(usuario.getEmail())
        .rol(usuario.getRol())
        .permisos(usuario.getPermisos())
        .build();
  }

  public void findOrCreateUser(AuthenticatedUser user){
    Optional<Usuario> usuarioOpt = usuariosRepository.findByEmail(user.getEmail());

    if (usuarioOpt.isPresent()){
      if (usuarioOpt.get().getPassword() != null){
        throw new UsuarioYaRegistrado("Este usuario ya se encuentra registrado en el sistema");
      }
    } else {
      Usuario usuario = Usuario.builder()
          .nombre(user.getNombre())
          .apellido(user.getApellido())
          .email(user.getEmail())
          .password(null)
          .provider_id(user.getProvider_id())
          .rol(Rol.CONTRIBUYENTE)
          .permisos(Set.of(Permiso.VER_HECHOS, Permiso.CARGAR_HECHOS, Permiso.SOLICITAR_ELIMINACION, Permiso.VER_SOLICITUDES))
          .build();

      usuariosRepository.save(usuario);
    }

  }
}
