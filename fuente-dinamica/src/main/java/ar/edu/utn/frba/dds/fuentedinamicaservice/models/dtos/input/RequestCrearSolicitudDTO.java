package ar.edu.utn.frba.dds.fuentedinamicaservice.models.dtos.input;

import ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Info.Hecho;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Solicitud.HechoModificado;
import lombok.Data;

@Data
public class RequestCrearSolicitudDTO {
  Long id;
  ModificacionesDTO cambios;
}
