package ar.edu.utn.frba.dds.fuentedinamicaservice.controllers;

import ar.edu.utn.frba.dds.fuentedinamicaservice.models.dtos.input.RequestCrearSolicitudDTO;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.dtos.input.RequestEstadoDTO;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.dtos.output.SolicitudDeModificacionDTO;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Solicitud.HechoModificado;
import ar.edu.utn.frba.dds.fuentedinamicaservice.service.ISolicitudService;
import ar.edu.utn.frba.dds.fuentedinamicaservice.service.IHechosService;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/")
public class SolicitudModificacionController {

    private final ISolicitudService solicitudService;
    private final IHechosService hechoService;

    public SolicitudModificacionController (ISolicitudService solicitudService, IHechosService hechosService) {
        this.solicitudService = solicitudService;
        this.hechoService = hechosService;

    }

    @PostMapping(
        value = "/solicitud",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public void crearSolicitud(
        @RequestPart("datos") RequestCrearSolicitudDTO request,
        @RequestPart(value = "multimedia", required = false) List<MultipartFile> archivos
    ) throws IOException {

        // Construye el HechoModificado con los datos
        HechoModificado hechoModificado = new HechoModificado(request.getCambios());

        // IMPORTANTE: ahora los archivos vienen correctamente en 'archivos'
        this.solicitudService.almacenarSolicitudDeModificacion(
            request.getId(),
            hechoModificado,
            archivos
        );
    }


    @GetMapping("/solicitud")
    public List<SolicitudDeModificacionDTO> obtenerSolicitudes(){
        return this.solicitudService.obtenerSolicitudes();
    }

    @GetMapping("/solicitudesPendientes")
    public List<SolicitudDeModificacionDTO> obtenerSolicitudesPendientes(){
        return this.solicitudService.obtenerSolicitudesPendientes();
    }

    @PostMapping("/estadoSolicitud")
    public void cambiarEstado(@RequestBody RequestEstadoDTO req) {


        if (req.getSugerencias() == null) {
            System.out.println("-> Llamando a actualizarEstadoRevisionSolicitud");
            this.solicitudService.actualizarEstadoRevisionSolicitud(req.getId(), req.getEstado(), req.getIdAdmin());
        } else {
            System.out.println("-> Llamando a aceptarSolicitudConSugerencias");
            this.solicitudService.aceptarSolicitudConSugerencias(req.getId(), "aceptado_con_sugerencia", req.getIdAdmin(), req.getSugerencias());
        }

    }

    @GetMapping("/solicitudModificacion/{id}")
    public SolicitudDeModificacionDTO obtenerSolicitudDeModificacionPorId(@PathVariable Long id){

        return this.solicitudService.obtenerSolicitudDeModificacionPorId(id);
    }

    @GetMapping(value = "/multimediaHechoModificado/{nombreArchivo}",
        produces = MediaType.IMAGE_PNG_VALUE) // o ALL
    public ResponseEntity<byte[]> getMultimediaHechoModificado(@PathVariable String nombreArchivo) throws IOException {

        byte[] data = this.hechoService.obtenerMultimedia(nombreArchivo);

        return ResponseEntity
            .ok()
            .contentType(MediaType.IMAGE_PNG) // PNG, JPEG, etc.
            .body(data);
    }


}
