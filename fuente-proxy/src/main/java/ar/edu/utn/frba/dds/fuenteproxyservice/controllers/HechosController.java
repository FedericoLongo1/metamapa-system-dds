package ar.edu.utn.frba.dds.fuenteproxyservice.controllers;

import ar.edu.utn.frba.dds.fuenteproxyservice.models.dtos.HechoOutputDTO;
import ar.edu.utn.frba.dds.fuenteproxyservice.models.dtos.SolicitudEliminacionInputDTO;
import ar.edu.utn.frba.dds.fuenteproxyservice.models.dtos.SolicitudEliminacionOutputDTO;
import ar.edu.utn.frba.dds.fuenteproxyservice.services.IHechosService;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/")
public class HechosController {
    private IHechosService hechosService;

    public HechosController(IHechosService hechosService) {
        this.hechosService = hechosService;
    }

    @GetMapping("/hechos")
    public Mono<List<HechoOutputDTO>> buscarTodos() {
        return this.hechosService.buscarHechos();
    }

    @GetMapping("/hechosActualizados")
    public Mono<List<HechoOutputDTO>> buscarHechosActualizados() {
        return this.hechosService.obtenerHechosActualizados(LocalDateTime.now());
    }

    @PatchMapping("/hecho")
    public void solicitarEliminacionHecho(@RequestBody SolicitudEliminacionInputDTO solicitud) {
        this.hechosService.solicitarEliminacionHecho(solicitud);
    }

}
