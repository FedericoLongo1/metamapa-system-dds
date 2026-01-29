package ar.edu.utn.frba.dds.fuentedinamicaservice.service;

import ar.edu.utn.frba.dds.fuentedinamicaservice.models.dtos.input.ModificacionesDTO;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.dtos.output.SolicitudDeModificacionDTO;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.dtos.output.SugerenciasDTO;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Info.Hecho;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Solicitud.*;
import java.io.IOException;
import org.springframework.stereotype.Service;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;

@Service
public interface ISolicitudService {

  void almacenarSolicitudDeModificacion(Long id_hecho, HechoModificado cambios, List<MultipartFile> imagenes) throws IOException;

  void aceptarSolicitudConSugerencias(Long idSolicitud, String estado, Long idAdmin, SugerenciasDTO sugerencias);

  void modificarHecho(Hecho hechoViejo, HechoModificado modificaciones, SolicitudDeModificacion solicitud, EstadoRevision nuevoEstado, SugerenciaSolicitud sugerencias);

  void actualizarEstadoRevisionSolicitud(Long idSolicitud, String estado, Long idAdmin);

  List<SolicitudDeModificacionDTO> obtenerSolicitudes();

  List<SolicitudDeModificacionDTO> obtenerSolicitudesPendientes();

  SolicitudDeModificacionDTO obtenerSolicitudDeModificacionPorId(Long id);

  List<String> guardarArchivos(List<MultipartFile> archivos) throws IOException;

  void eliminarArchivos(List<String> paths);

  byte[] obtenerImagenCambiosHecho(String nombreArchivo);
}
