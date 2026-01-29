package ar.edu.utn.frba.dds.services.impl;


import ar.edu.utn.frba.dds.models.dto.output.EstadisticasEliminacionDTO;
import ar.edu.utn.frba.dds.models.dto.output.HechosEstadisticasDTO;
import ar.edu.utn.frba.dds.models.repositories.IHechoRepository;
import ar.edu.utn.frba.dds.models.repositories.ISolicitudesDeEliminacionRepository;
import ar.edu.utn.frba.dds.services.IEstadisticasService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class EstadisticasService implements IEstadisticasService {

  private IHechoRepository hechoRepository;
  private ISolicitudesDeEliminacionRepository solicitudesRepository;

  public EstadisticasService(IHechoRepository hechoRepository, ISolicitudesDeEliminacionRepository solicitudesRepository) {
    this.hechoRepository = hechoRepository;
    this.solicitudesRepository = solicitudesRepository;
  }

  @Override
  public List<HechosEstadisticasDTO> obtenerDatosEstadisticas(){
    return this.hechoRepository.ObtenerDatosEstadisticas();
  }

  @Override
  public List<EstadisticasEliminacionDTO> obtenerSolicitudesSpam(){
    return this.solicitudesRepository.cantidadSolicitudesSpam();
  }

}