package ar.edu.utn.frba.dds.estadisticas.models.repositories;


import ar.edu.utn.frba.dds.estadisticas.models.Informe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface IEstadisticasRepository extends JpaRepository<Informe,Long> {
    //TODO agregar donde buscar los datos

    @Query(value = """
      SELECT
          c.handle                                   AS coleccion_handle,
          h.id                                       AS hecho_id,
          COALESCE(p.nombre, 'DESCONOCIDA')          AS provincia,
          cat.nombre                                 AS categoria,
          HOUR(h.fecha_del_acontecimiento)           AS hora_dia,
          (
            SELECT COUNT(sde.id)
            FROM solicitud_de_eliminacion sde
            JOIN estado_solicitud es ON es.id = sde.id_estado_actual
            WHERE sde.id_hecho = h.id
              AND es.estado = 'SPAM'
          )                                          AS spam_count
      FROM hechos_coleccion hc
      JOIN coleccion      c   ON c.handle    = hc.id_coleccion
      JOIN hecho          h   ON h.id        = hc.id_hecho
      LEFT JOIN categoria cat ON cat.id      = h.id_categoria
      LEFT JOIN localidad l   ON l.id        = h.id_localidad
      LEFT JOIN provincia p   ON p.id        = l.id_provincia
      WHERE h.vigencia = 1
      """, nativeQuery = true)
    List<Object[]> BuscarEstadisticas();
}
