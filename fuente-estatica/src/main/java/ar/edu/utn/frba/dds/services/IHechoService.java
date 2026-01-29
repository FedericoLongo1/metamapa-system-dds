package ar.edu.utn.frba.dds.services;

import ar.edu.utn.frba.dds.models.dto.output.HechoDTOOutput;

import java.util.List;

public interface IHechoService {
     List<HechoDTOOutput> obtenerHechos();
     List<HechoDTOOutput> hechosDeUnArchivo(String path);
     List<HechoDTOOutput> obtenerHechosActualizados();
    // void actualizarVigenciaHecho(Integer idHecho);

  void actualizarVigenciaHecho(Long idHecho);
}
