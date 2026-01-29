package ar.edu.utn.frba.dds.services;

import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

public interface IArchivoService {
   // void cargarHechosDesdeArchivo(String path);
     void cargarArchivo(String path);
     void cargarHechosDesdeArchivo(MultipartFile file) throws IOException;

}
