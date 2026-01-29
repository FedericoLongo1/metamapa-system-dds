package ar.edu.utn.frba.dds.controllers;

import static java.lang.Integer.parseInt;

import ar.edu.utn.frba.dds.models.dto.input.ArchivoDTO;
import ar.edu.utn.frba.dds.models.dto.output.HechoDTOOutput;
import ar.edu.utn.frba.dds.models.repositories.IArchivoRepository;
import ar.edu.utn.frba.dds.models.repositories.IHechoRepository;
import ar.edu.utn.frba.dds.services.IArchivoService;
import ar.edu.utn.frba.dds.services.IHechoService;
import lombok.experimental.Delegate;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.List;


@RestController
@RequestMapping("/")
public class HechosController {
    private final IHechoService hechosService;
    private final IArchivoService archivoService;


    public HechosController(IHechoService hechosService, IArchivoService archivoService) {
        this.archivoService = archivoService;
        this.hechosService = hechosService;
    }

    @GetMapping("/hechos")
    public List<HechoDTOOutput> buscar(@RequestParam(required = false) String path) {
        if (path != null && !path.isEmpty()) {
            return this.hechosService.hechosDeUnArchivo(path);
        }
        return this.hechosService.obtenerHechos();
    }

    @GetMapping("/hechos/hechosActualizados")
    public List<HechoDTOOutput> buscarHechosActualizados() {

        return this.hechosService.obtenerHechosActualizados();

    }


    @PostMapping("/hechos")
    public void cargarHechos(@RequestBody ArchivoDTO archivoDTO) {
        this.archivoService.cargarArchivo(archivoDTO.getPath());
    }

    //TODO: Carga asincrónica y devolver mensaje de confirmación de la carga

    @PostMapping("/archivo")
    public ResponseEntity<String> registrarArchivo(@RequestParam("file") MultipartFile file) throws IOException {
        System.out.println(file.getOriginalFilename());

        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("El archivo proporcionado está vacío.");
        }

        try {
            archivoService.cargarHechosDesdeArchivo(file);
            return ResponseEntity.ok("Archivo procesado exitosamente.");

        } catch (Exception e){

            e.printStackTrace();

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Ocurrió un error al procesar el archivo.");
        }

     //   archivoService.cargarArchivo(archivoDTO.getPath());
    }

    @PatchMapping("/hechos")
    public void eliminarHecho(@PathVariable String id){
        this.hechosService.actualizarVigenciaHecho(Long.parseLong(id));
    }


    /*
    @PostMapping("/archivo")
    public void registrarArchivo(@RequestBody ArchivoDTO archivoDTO) {
        archivoService.cargarArchivo(archivoDTO.getPath());
    }

     */

}
