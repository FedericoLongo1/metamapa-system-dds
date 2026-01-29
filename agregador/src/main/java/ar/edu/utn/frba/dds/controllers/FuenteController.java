package ar.edu.utn.frba.dds.controllers;

import ar.edu.utn.frba.dds.models.dto.input.FuenteDTO;
import ar.edu.utn.frba.dds.models.entities.Fuente.Fuente;
import ar.edu.utn.frba.dds.models.entities.Fuente.TipoFuente;
import ar.edu.utn.frba.dds.services.IFuenteService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.Duration;
import java.util.List;

@RestController
@RequestMapping("admin/fuentes")
public class FuenteController {

    private final IFuenteService fuenteService;

    public FuenteController(IFuenteService fuenteService) {
        this.fuenteService = fuenteService;
    }

    @PostMapping()
    public ResponseEntity<String> registrarFuente(@RequestBody FuenteDTO fuenteDTO) {
        try {
            fuenteService.crearFuente(fuenteDTO);
            return ResponseEntity.status(HttpStatus.OK).body("Fuente registrada y hechos cargados con éxito");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(" Error al registrar fuente: " + e.getMessage());
        }
    }
    @GetMapping()
    public List<Fuente> obtenerFuentes(){
        return this.fuenteService.obtenerFuentes();
    }

    @PostMapping("/csv")
    public ResponseEntity<?> subirHechosCSVFuenteEstatica(@RequestParam("file") MultipartFile file, @RequestParam("id") Long id){
        Fuente fuente = fuenteService.buscarFuentePorIdYTipo(id, TipoFuente.ESTATICA.toString());
        MultipartBodyBuilder builder = new MultipartBodyBuilder();

        WebClient webClient = WebClient.builder().build();

        builder.part("file", file.getResource()); // para enviar directamente el stream de bytes se usa getResource

        try {
            return webClient
                .post()
                .uri(fuente.getUrl() + "/archivo")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(BodyInserters.fromMultipartData(builder.build()))
                .retrieve()
                .bodyToMono(ResponseEntity.class)
                .timeout(Duration.ofMinutes(4)) //TODO: poner timeout en properties
                .block();
        } catch (WebClientResponseException e){

            return ResponseEntity
                .status(e.getStatusCode())
                .body(e.getResponseBodyAsString());
        } catch (Exception e){

            return ResponseEntity.internalServerError()
                .body("Error de comunicación con el servicio de procesamiento.");
        }
    }

}
