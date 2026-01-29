package ar.edu.utn.frba.dds.models.repositories;

import ar.edu.utn.frba.dds.models.entities.archivos.Archivo;
import java.util.List;

public interface IArchivoRepository {


    void agregarArchivo(Archivo archivo);

    List<Archivo> buscarArchivos();
    boolean existeArchivo(String path);

    public Archivo buscarArchivoPorPath(String path);
}
