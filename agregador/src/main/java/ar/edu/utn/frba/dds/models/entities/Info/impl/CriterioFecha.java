package ar.edu.utn.frba.dds.models.entities.Info.impl;

import ar.edu.utn.frba.dds.models.entities.Info.Coleccion;
import ar.edu.utn.frba.dds.models.entities.Info.Criterio;
import ar.edu.utn.frba.dds.models.entities.Info.Hecho;
import ar.edu.utn.frba.dds.models.entities.Info.criterios.Respuesta;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@DiscriminatorValue("FECHA")
public class CriterioFecha extends Criterio {

  @Override
  public boolean cumpleCriterio(Hecho hecho, List<Respuesta> respuestas) {
    try {
      String strDesde = buscarRespuesta(respuestas, "fecha_desde");
      String strHasta = buscarRespuesta(respuestas, "fecha_hasta");

      if (strDesde == null || strHasta == null) {
        return false;
      }
      LocalDateTime fechaHecho = hecho.getFechaDelAcontecimiento();
      if (fechaHecho == null) {
        return false; // Hecho sin fecha no cumple
      }

      LocalDateTime fechaDesdeInicio = LocalDate.parse(strDesde).atStartOfDay();

      LocalDateTime fechaHastaFin = LocalDate.parse(strHasta).plusDays(1).atStartOfDay();

      boolean esDespuesDeInicio = !fechaHecho.isBefore(fechaDesdeInicio);
      boolean esAntesDeFin = fechaHecho.isBefore(fechaHastaFin);

      return esDespuesDeInicio && esAntesDeFin;

    } catch (Exception e) {
      return false;
    }
  }
}