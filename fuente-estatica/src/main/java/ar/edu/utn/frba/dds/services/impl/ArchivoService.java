package ar.edu.utn.frba.dds.services.impl;

import java.io.IOException;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import ar.edu.utn.frba.dds.models.dto.input.HechoDTOInput;
import ar.edu.utn.frba.dds.models.entities.Hecho;
import ar.edu.utn.frba.dds.models.entities.adapters.CSVAdapter;
import ar.edu.utn.frba.dds.models.entities.archivos.Archivo;
import ar.edu.utn.frba.dds.models.entities.archivos.ArchivoBuilder;
import ar.edu.utn.frba.dds.models.repositories.IArchivoRepository;
import ar.edu.utn.frba.dds.models.repositories.IHechoRepository;
import ar.edu.utn.frba.dds.services.IArchivoService;
import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;

@Service
public class ArchivoService implements IArchivoService {
    private List<String> estructura = List.of("Título","Descripción","Categoría","Latitud","Longitud","Fecha del hecho");
    private IArchivoRepository archivoRepository;
    private IHechoRepository hechosRepository;

    public ArchivoService(IArchivoRepository archivoRepositorio, IHechoRepository hechosRepository){
        this.archivoRepository = archivoRepositorio;
        this.hechosRepository = hechosRepository;

        //CSVAdapter.estructura.clear();
        CSVAdapter.setEstructura(estructura);

        //String pathPorDefecto = "src/main/java/ar/edu/utn/frba/dds/fuenteestaticaservice/models/entities/cargaCSV/desastres_naturales_argentina.csv";

        //Archivo unArchivo = ArchivoBuilder.crearArchivo(pathPorDefecto);

        //archivoRepositorio.agregarArchivo(unArchivo);
        //this.cargarHechosDesdeArchivo(pathPorDefecto); // <-- esto carga al repo

    }


    /*@Override
    public void cargarHechosDesdeArchivo(String path) {
        Archivo archivoEncontrado = archivoRepository.buscarArchivoPorPath(path);

        List<Hecho> hechos = archivoEncontrado.leerArchivo();

        hechos.forEach(h -> h.setArchivo(archivoEncontrado));

        hechosRepository.limpiarHechosArchivo(path, hechos);
    }

     */

    @Value("${hechos.upload-dir}")
    private String uploadDir;

    @Override
    public void cargarArchivo(String nombreArchivo){
        /*Archivo nuevoArchivo = ArchivoBuilder.crearArchivo(path);
        this.archivoRepository.agregarArchivo(nuevoArchivo);

         */
        //cargarHechosDesdeArchivo(path);

    }


    @Override
    public void cargarHechosDesdeArchivo(MultipartFile file) throws IOException {
      // Para evitar problemas si el navegador envía la ruta completa
      String fileName = StringUtils.cleanPath(file.getOriginalFilename());

      Path targetPath = Paths.get(uploadDir).resolve(fileName).normalize();

      // Crea directorio si no existe
      Files.createDirectories(targetPath.getParent());

      Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

      // Obtener la ruta absoluta como String
      String absolutePathStr = targetPath.toAbsolutePath().toString();
      System.out.println("Archivo guardado en: " + absolutePathStr);


        //TODO: ver como asignar el archivo a los hechos para poder utilizar el converter

        Archivo nuevoArchivo = ArchivoBuilder.crearArchivo(absolutePathStr);
        List<HechoDTOInput> hechosCSV = CSVAdapter.read(nuevoArchivo.getPath());

        List<Hecho> hechos = Flux.fromIterable(hechosCSV)
            .map(h -> {
                Hecho unHecho = Hecho.of(h);
                unHecho.setArchivo(nuevoArchivo);
                return unHecho;
            })
            .collectList()
            .block();

      if (hechos == null || hechos.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
       // archivoRepository.save(nuevoArchivo);
        hechosRepository.saveAll(hechos);
    }




}

