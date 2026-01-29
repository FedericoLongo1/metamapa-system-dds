package ar.edu.utn.frba.dds.services;

import ar.edu.utn.frba.dds.models.dto.input.RequestModificacionDTO;
import ar.edu.utn.frba.dds.models.dto.output.SolicitudDeEliminacionOutputDTO;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;

public interface ISolicitudService {
     List<SolicitudDeEliminacionOutputDTO> obtenerSolicitudes();
     void solicitarEliminar(Long id_hecho, String contenido);
     void aceptarSolicitud(Long id_administrador, Long idSolicitud);
     void rechazarSolicitud(Long id_administrador, Long idSolicitud);
     void manejarSolicitud(Long idUsuario,Long idHecho, String estado);
     SolicitudDeEliminacionOutputDTO obtenerSolicitudDeEliminacionPorId(Long idHecho);
     void  redirigirModificacion(RequestModificacionDTO modificacion, List<MultipartFile> archivos);


}
