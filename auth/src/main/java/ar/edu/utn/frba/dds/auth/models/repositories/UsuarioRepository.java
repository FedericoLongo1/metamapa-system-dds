package ar.edu.utn.frba.dds.auth.models.repositories;

import ar.edu.utn.frba.dds.auth.models.entities.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
  List<Usuario> email(String email);

  Optional<Usuario> findByEmail(String email);
}
