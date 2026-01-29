package ar.edu.utn.frba.dds.services;

import ar.edu.utn.frba.dds.models.dto.input.CategoriaDTO;
import ar.edu.utn.frba.dds.models.dto.output.HechoDTO;
import ar.edu.utn.frba.dds.models.entities.Info.Hecho;

import ar.edu.utn.frba.dds.models.dto.output.SolicitudDeEliminacionOutputDTO;
import java.util.List;
import java.util.Optional;
import org.springframework.http.ResponseEntity;

public interface IHechoService {

    List<HechoDTO> buscarHechosDeUnaFuente(Long idFuente, String nombreArchivo);
    void etiquetarHecho(Long idHecho, List<String> etiquetas);
    void registrarEtiqueta(String nombre);
    Hecho obtenerHechoPorId(Long id);

    List<CategoriaDTO> obtenerCategorias();

    ResponseEntity<byte[]> redirigirMultimediaHecho(Long idHecho, String nombreArchivo);
}
