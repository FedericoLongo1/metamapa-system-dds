package ar.edu.utn.frba.dds.fuentedinamicaservice.service;

import ar.edu.utn.frba.dds.fuentedinamicaservice.models.dtos.input.HechoInputDTO;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.dtos.output.HechoOutputDTO;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.dtos.output.SugerenciasDTO;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Info.Categoria;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Info.Hecho;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public interface IHechosService {
  List<HechoOutputDTO> devolverHechos();

  List<HechoOutputDTO> devolverHechosDeUsuario(Long id_contribuyente);

  HechoOutputDTO obtenerHechoPorId(Long id);

  Page<HechoOutputDTO> devolverHechosPaginaDeUsuario(Long id_contribuyente, int page, int size);

  HechoOutputDTO subirHecho(HechoInputDTO hecho);
  
  /*
  HechoOutputDTO subirHecho(HechoInputDTO hecho,List<MultipartFile> archivos);
  */

  void actualizarEstadoHecho(Long idHecho, String estado, Long idAdmin);

  void aceptarHechoConSugerencias(Long idHecho, String estado, Long idAdmin, SugerenciasDTO sugerencias);

  List<HechoOutputDTO> devolverHechosARevisar();

  List<HechoOutputDTO> obtenerHechosActualizados();

  void actualizarVigenciaHecho(Long idHecho);

  List<Categoria> obtenerCategorias();

  public byte[] obtenerMultimedia(String nombreArchivo);


}
