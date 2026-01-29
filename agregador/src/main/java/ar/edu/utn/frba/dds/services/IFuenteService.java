package ar.edu.utn.frba.dds.services;

import ar.edu.utn.frba.dds.models.dto.input.FuenteDTO;
import ar.edu.utn.frba.dds.models.entities.Fuente.Fuente;

import java.util.List;

public interface IFuenteService {

     void crearFuente(FuenteDTO fuenteACrear);
     List<Fuente> obtenerFuentes();

     Fuente buscarFuentePorIdYTipo(Long id, String tipo);
}
