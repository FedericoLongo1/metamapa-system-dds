package ar.edu.utn.frba.dds.models.repositories;

import ar.edu.utn.frba.dds.models.entities.Info.Categoria;
import ar.edu.utn.frba.dds.models.entities.TemplateConsenso.Consenso;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface IConsensoRepository extends JpaRepository<Consenso, Long> {
    Optional<Consenso> findByTipo(String tipo);
}
