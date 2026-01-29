package ar.edu.utn.frba.dds.fuentedinamicaservice.models.repositories;

import ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Info.Etiqueta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface IEtiquetaRepository extends JpaRepository<Etiqueta, Long> {
    List<Etiqueta> findByNombreEtiquetaIn(List<String> etiquetas);

    Optional<Etiqueta> findByNombreEtiqueta(String nombre);
}
