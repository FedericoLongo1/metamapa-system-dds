package ar.edu.utn.frba.dds.fuenteproxyservice;

import ar.edu.utn.frba.dds.fuenteproxyservice.models.dtos.HechoOutputDTO;
import ar.edu.utn.frba.dds.fuenteproxyservice.models.repositorios.ISolicitudEliminacionRepositorio;
import ar.edu.utn.frba.dds.fuenteproxyservice.services.adapters.IAdapterExternalService;
import ar.edu.utn.frba.dds.fuenteproxyservice.services.impl.HechosService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDateTime;
import java.util.List;

@SpringBootTest
@ExtendWith(MockitoExtension.class)
class HechosServiceTest {

    @Value("${time.since.update}")
    private String timeSinceUpdate;

    @Mock
    private IAdapterExternalService adapterMock1;

    @Mock
    private IAdapterExternalService adapterMock2;

    private HechosService hechosService;

    private HechoOutputDTO hechoReciente;
    private HechoOutputDTO hechoAntiguo;
    private HechoOutputDTO hechoSinFechaModificacion;
    private HechoOutputDTO hechoCualquiera;
    @Mock
    ISolicitudEliminacionRepositorio solicitudEliminacionRepositorio;
    @BeforeEach
    void setUp() {
        LocalDateTime fechaPeticion = LocalDateTime.now();


        hechoReciente = HechoOutputDTO.builder()
                .id(1L)
                .titulo("Evento reciente")
                .descripcion("Descripción corta")
                .categoria("Categoría X")
                .latitud(34.56)
                .longitud(-58.45)
                .fechaDelAcontecimiento(fechaPeticion.minusHours(5))
                .fechaDeCarga(fechaPeticion.minusDays(1))
                .fechaDeModificacion(fechaPeticion.minusMinutes(50)) //50mins
                .build();

        hechoAntiguo = HechoOutputDTO.builder()
                .id(2L)
                .titulo("Evento antiguo")
                .descripcion("Descripción larga")
                .categoria("Categoría Y")
                .latitud(40.75)
                .longitud(-73.98)
                .fechaDelAcontecimiento(fechaPeticion.minusHours(30))
                .fechaDeCarga(fechaPeticion.minusDays(3))
                .fechaDeModificacion(fechaPeticion.minusHours(28))
                .build();

        hechoSinFechaModificacion = HechoOutputDTO.builder()
                .id(3L)
                .titulo("Evento sin fecha de modificación")
                .descripcion("Descripción neutra")
                .categoria("Categoría Z")
                .latitud(51.5)
                .longitud(-0.12)
                .fechaDelAcontecimiento(fechaPeticion.minusHours(10))
                .fechaDeCarga(fechaPeticion.minusDays(2))
                .fechaDeModificacion(null)
                .build();
        hechoCualquiera = HechoOutputDTO.builder()
                .id(4L)
                .titulo("Evento 2")
                .descripcion("Otra descripción")
                .categoria("Categoría W")
                .latitud(38.5)
                .longitud(-59.2)
                .fechaDelAcontecimiento(LocalDateTime.now().minusHours(8))
                .fechaDeCarga(LocalDateTime.now().minusDays(2))
                .fechaDeModificacion(LocalDateTime.now().minusHours(6))
                .build();

        List<IAdapterExternalService> adapters = List.of(adapterMock1, adapterMock2);

        hechosService = new HechosService(adapters, timeSinceUpdate,solicitudEliminacionRepositorio);
    }

    @Test
    @DisplayName("Obtener todos los hechos de las servicios externos proxy")
    void obtenerHechos() {
        List<HechoOutputDTO> hechosMock1 = List.of(hechoReciente);
        List<HechoOutputDTO> hechosMock2 = List.of(hechoCualquiera,
                hechoAntiguo);

        Mockito.when(adapterMock1.buscarHechos()).thenReturn(Mono.just(hechosMock1));
        Mockito.when(adapterMock2.buscarHechos()).thenReturn(Mono.just(hechosMock2));

        StepVerifier.create(hechosService.buscarHechos())
                .expectNextMatches(lista -> lista.size() == 3 &&
                        lista.contains(hechoReciente) &&
                        lista.contains(hechoCualquiera) &&
                        lista.contains(hechoAntiguo))
                .verifyComplete();

    }

    @Test
    @DisplayName("Obtener los hechos actualizados segun la parametro configurado")
    void obtenerHechosActualizados() {
        LocalDateTime fechaPeticion = LocalDateTime.now();
        List<HechoOutputDTO> hechosMock = List.of(hechoReciente, hechoAntiguo);

        Mockito.when(adapterMock1.buscarHechos()).thenReturn(Mono.just(hechosMock));
        Mockito.when(adapterMock2.buscarHechos()).thenReturn(Mono.just(List.of()));


        StepVerifier.create(hechosService.obtenerHechosActualizados(fechaPeticion))
                .expectNextMatches(lista -> lista.size() == 1 && lista.contains(hechoReciente))
                .verifyComplete();
    }

    @Test
    @DisplayName("Obtener hechos actualizados pero que no rompa al haber alguno sin fecha de modificación")
    void obtenerHechoActualizados2() {
        LocalDateTime fechaPeticion = LocalDateTime.now();
        List<HechoOutputDTO> hechosMock = List.of(hechoReciente, hechoSinFechaModificacion);

        Mockito.when(adapterMock1.buscarHechos()).thenReturn(Mono.just(hechosMock));
        Mockito.when(adapterMock2.buscarHechos()).thenReturn(Mono.just(List.of()));



        StepVerifier.create(hechosService.obtenerHechosActualizados(fechaPeticion))
                .expectNextMatches(lista -> lista.size() == 2 && lista.contains(hechoReciente) && lista.contains(hechoSinFechaModificacion))
                .verifyComplete();
    }
}