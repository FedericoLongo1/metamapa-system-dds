package ar.edu.utn.frba.dds.services;

import ar.edu.utn.frba.dds.models.dto.input.ColeccionInputDTO;
import ar.edu.utn.frba.dds.models.dto.input.FiltroDTO;
import ar.edu.utn.frba.dds.models.dto.output.ColeccionOutputDTO;
import ar.edu.utn.frba.dds.models.dto.output.HechoDTO;
import ar.edu.utn.frba.dds.models.entities.Info.Criterio;
import ar.edu.utn.frba.dds.models.entities.Info.Hecho;
import ar.edu.utn.frba.dds.models.entities.TemplateConsenso.Consenso;
import org.springframework.data.domain.Page;

import java.util.List;

public interface IColeccionService {

  ColeccionOutputDTO crearColeccion(ColeccionInputDTO coleccionInputDTO);

  List<ColeccionOutputDTO> obtenerColecciones();
  ColeccionOutputDTO obtenerColeccionPorHandle (String handle);

  Page<ColeccionOutputDTO> obtenerColeccionesPagina(int page, int size);

  List<HechoDTO> devolverHechosDeUnaColeccion(String handle, Boolean curada);
  List<HechoDTO> devolverHechosDeUnaColeccionFiltrados(String handle, Boolean curada, FiltroDTO filtro);
  boolean cumpleFiltro(Hecho unHecho, FiltroDTO filtro);

  List<HechoDTO> obtenerTodosLosHechosDeColeccion(String handle);

  void modificarFuenteDeColeccion(String handle, List<Long> fuenteId);

  void cambiarAlgoritmoDeConsenso(String handle,String nombreAlgoritmo);

  void eliminarColeccion(String handle);

  ColeccionOutputDTO actualizarColeccion(String handle,ColeccionInputDTO coleccionModificada);

    List<Criterio> obtenerTodosLosCriterios();

  List<Consenso> obtenerTodosLosAlgoritmos();

  List<ColeccionOutputDTO> buscar(String q, Integer limit);


  byte[] obtenerMultimedia(String nombreArchivo);
}
