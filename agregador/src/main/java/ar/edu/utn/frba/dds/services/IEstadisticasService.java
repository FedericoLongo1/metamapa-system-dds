package ar.edu.utn.frba.dds.services;


import ar.edu.utn.frba.dds.models.dto.output.EstadisticasEliminacionDTO;
import ar.edu.utn.frba.dds.models.dto.output.HechosEstadisticasDTO;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public interface IEstadisticasService {

  List<EstadisticasEliminacionDTO> obtenerSolicitudesSpam();

  List<HechosEstadisticasDTO> obtenerDatosEstadisticas();
}
