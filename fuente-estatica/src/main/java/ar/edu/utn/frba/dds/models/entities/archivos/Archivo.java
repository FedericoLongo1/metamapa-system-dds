package ar.edu.utn.frba.dds.models.entities.archivos;

import ar.edu.utn.frba.dds.models.entities.Hecho;
import java.util.List;

public interface Archivo {

  List<Hecho> leerArchivo();

  List<Hecho> obtenerHechos();

  String getPath();

}
