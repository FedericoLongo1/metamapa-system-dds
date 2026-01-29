package ar.edu.utn.frba.dds.models.repositories.impl;

import ar.edu.utn.frba.dds.models.entities.archivos.Archivo;
import ar.edu.utn.frba.dds.models.repositories.IArchivoRepository;
import lombok.Getter;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Repository
public class ArchivoRepository implements IArchivoRepository {
    @Getter
    private List<Archivo> archivos;
    public ArchivoRepository() {
        archivos = new ArrayList<>();
    }
    @Override
    public void agregarArchivo(Archivo archivo) {
        this.archivos.add(archivo);
    }

    @Override
    public List<Archivo> buscarArchivos() {
        return this.archivos;
    }

    @Override
    public boolean existeArchivo(String path) {
        return !archivos.stream().filter(a -> Objects.equals(a.getPath(), path)).toList().isEmpty();
    }

    @Override
    public Archivo buscarArchivoPorPath(String path){

        List<Archivo> archivoEncontrado = this.archivos.stream()
            .filter(a -> a.getPath().equals(path))
            .toList();

      //  System.out.println("Se encontro el archivo: " + !archivoEncontrado.isEmpty());

        if (archivoEncontrado.isEmpty()){
            throw new RuntimeException("no se encontro el archivo");
        }


        return archivoEncontrado.get(0);
    }

}
