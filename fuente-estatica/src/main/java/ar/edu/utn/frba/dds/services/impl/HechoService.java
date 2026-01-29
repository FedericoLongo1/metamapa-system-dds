package ar.edu.utn.frba.dds.services.impl;

import ar.edu.utn.frba.dds.models.dto.output.HechoDTOOutput;
import ar.edu.utn.frba.dds.models.entities.Hecho;
import ar.edu.utn.frba.dds.models.entities.adapters.CSVAdapter;
import ar.edu.utn.frba.dds.models.entities.archivos.Archivo;
import ar.edu.utn.frba.dds.models.entities.archivos.ArchivoBuilder;
import ar.edu.utn.frba.dds.models.repositories.IArchivoRepository;
import ar.edu.utn.frba.dds.models.repositories.IHechoRepository;
import ar.edu.utn.frba.dds.services.IHechoService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class HechoService implements IHechoService {
    private final IArchivoRepository archivoRepositorio;
    private final IHechoRepository hechosRepository;
    private Integer horasDesdeActualizacion;

    @Value("${hechos.upload-dir}")
    private String uploadDir;

    public HechoService (IArchivoRepository archivoRepositorio, IHechoRepository hechosRepository, @Value("${time.since.update}") String timeSinceUpdate) {
        this.archivoRepositorio = archivoRepositorio;
        this.hechosRepository = hechosRepository;

        CSVAdapter.setEstructura(List.of("Título","Descripción","Categoría","Latitud","Longitud","Fecha del hecho"));

      //  Archivo unArchivo = ArchivoBuilder.crearArchivo("src/main/java/ar/edu/utn/frba/dds/fuenteestaticaservice/models/entities/cargaCSV/desastres_naturales_argentina.csv");
      //  archivoRepositorio.agregarArchivo(unArchivo);

        this.horasDesdeActualizacion = Integer.parseInt(timeSinceUpdate);
    }

    @Override
    public List<HechoDTOOutput> obtenerHechos(){
        return this.hechosRepository.findAll()
                .stream()
                .filter(Hecho::getVigente)
                .map(HechoDTOOutput::of)
                .toList();
    }


    @Override
    public List<HechoDTOOutput> hechosDeUnArchivo(String nombreArchivo){
      //  Archivo unArchivo = this.archivoRepositorio.buscarArchivoPorPath(path);
        //List<Hecho> hechos = this.hechosRepository.findAllByArchivo(path);


        Path targetPath = Paths.get(uploadDir, nombreArchivo);

        String path = System.getProperty("user.dir") + "\\" + String.valueOf(targetPath);

        Archivo nuevoArchivo = ArchivoBuilder.crearArchivo(path);

        Archivo archivo = ArchivoBuilder.crearArchivo(nombreArchivo);
        List<Hecho> hechos = hechosRepository.findAllByArchivo(archivo);

        return hechos
            .stream()
            .map(HechoDTOOutput::of)
            .toList();
    }


    @Override
    public List<HechoDTOOutput> obtenerHechosActualizados() {
        return this.hechosRepository.findAll()
            .stream()
            .filter(hecho -> Duration.between(hecho.getFechaDeModificacion(), LocalDateTime.now())
                .toHours() < horasDesdeActualizacion)
            .map(HechoDTOOutput::of)
            .toList();
    }

    @Override
    public void actualizarVigenciaHecho(Long idHecho){
        this.hechosRepository.findById(idHecho).get().cambiarVigencia(false);
    }
}
