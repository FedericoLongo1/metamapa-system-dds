package ar.edu.utn.frba.dds.models.repositories;

import ar.edu.utn.frba.dds.models.dto.output.HechosEstadisticasDTO;
import ar.edu.utn.frba.dds.models.entities.Fuente.Fuente;
import ar.edu.utn.frba.dds.models.entities.Info.Hecho;
import ar.edu.utn.frba.dds.models.entities.Lugar.Localidad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IHechoRepository extends JpaRepository<Hecho, Long> {

    @Query("""
  SELECT new ar.edu.utn.frba.dds.models.dto.output.HechosEstadisticasDTO(
    c.handle,
    c.titulo,
    cat.nombre,
    p.nombre,
    hour(h.fechaDelAcontecimiento)
  )
  FROM Coleccion c
    JOIN c.hechos h
    JOIN h.categoria cat
    JOIN h.lugarDelAcontecimiento.localidad l
    JOIN l.provincia p
""")
    List<HechosEstadisticasDTO> ObtenerDatosEstadisticas();
    Optional<Hecho> findByFuenteAndIdOrigen(Fuente fuente, Long idOrigen);

  List<Hecho> findTop1000ByLugarDelAcontecimiento_Localidad(Localidad lugarDelAcontecimientoLocalidad);
}
