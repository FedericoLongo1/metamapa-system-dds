package ar.edu.utn.frba.dds.models.repositories;

import ar.edu.utn.frba.dds.models.entities.Info.Etiqueta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IEtiquetaRepository extends JpaRepository<Etiqueta, Long> {
    List<Etiqueta> findByNombreEtiquetaIn(List<String> etiquetas);
}
