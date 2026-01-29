package ar.edu.utn.frba.dds.models.entities.archivos;

import java.util.Arrays;

public class ArchivoBuilder {
  public static Archivo crearArchivo(String path){

    String extension = obtenerExtension(path);

    switch (extension){
      case "csv":
        return new ArchivoCSV(path);
      default:
        throw new RuntimeException("Extension desconocida");
    }

  }

  static String obtenerExtension(String path){
    int lastDotIndex = path.lastIndexOf('.');

    return path.substring(lastDotIndex + 1);

  }
}
