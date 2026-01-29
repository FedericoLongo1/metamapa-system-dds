package ar.edu.utn.frba.dds.services.entities;

import ar.edu.utn.frba.dds.models.dto.input.FuenteDTO;
import ar.edu.utn.frba.dds.models.entities.Fuente.Fuente;
import ar.edu.utn.frba.dds.models.entities.Fuente.FuenteBuilder;
import ar.edu.utn.frba.dds.models.entities.Info.Hecho;
import ar.edu.utn.frba.dds.models.repositories.ICategoriaRepository;
import ar.edu.utn.frba.dds.models.repositories.IFuenteRepository;
import ar.edu.utn.frba.dds.models.repositories.IHechoRepository;
import ar.edu.utn.frba.dds.models.repositories.impl.FuenteRepository;
import ar.edu.utn.frba.dds.models.repositories.impl.HechoRepository;
import ar.edu.utn.frba.dds.services.IFuenteService;
import ar.edu.utn.frba.dds.services.impl.FuenteService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@SpringBootTest
public class FuentesTest {
    private IFuenteRepository fuenteRepository;
    private IFuenteService fuenteService;
    private IHechoRepository hechoRepository;
    private Fuente fuente;

    @BeforeEach
    public void init() {
        fuente = FuenteBuilder.build("hola123", "estatica");
       /* fuenteRepository = new FuenteRepository();
        hechoRepository = new HechoRepository();
        categoriaRepository = new CategoriaRepository()
        fuenteService = new FuenteService(fuenteRepository, hechoRepository, ,"");

        */
    };


    @DisplayName("Creamos una instancia de fuente")
    @Test
    public void crearFuente() {
        // Arrange
        IFuenteRepository mockFuenteRepository = Mockito.mock(IFuenteRepository.class);
        IHechoRepository mockHechoRepository = Mockito.mock(IHechoRepository.class);
        ICategoriaRepository mockCategoriaRepository = Mockito.mock(ICategoriaRepository.class);
        WebClient mockWebClient = Mockito.mock(WebClient.class);
        Fuente mockFuente = Mockito.mock(Fuente.class);


        FuenteService fuenteService = new FuenteService(mockFuenteRepository, mockHechoRepository, mockCategoriaRepository, "");
        fuenteService.setWebClient(mockWebClient);

        FuenteDTO dtoFuente = new FuenteDTO();
        dtoFuente.setUrl("http://test.com");
        dtoFuente.setFuente("ESTATICA");

        List<Hecho> expectedHechos = List.of(
                Hecho.of(
                        1L,
                        "Nuevo hecho actualizado",
                        "Descripción actualizada",
                        "Categoría test",
                        -34.0,
                        -58.0,
                        LocalDateTime.now(),
                        mockFuente
                )
        );

        // Mock behavior
        try (MockedStatic<FuenteBuilder> mockedStatic = Mockito.mockStatic(FuenteBuilder.class)) {
            mockedStatic.when(() -> FuenteBuilder.build(
                    Mockito.eq(dtoFuente.getUrl()),
                    Mockito.eq(dtoFuente.getFuente())
            )).thenReturn(mockFuente);

            Mockito.when(mockFuente.hechosDesdeFuente(Mockito.any(WebClient.class), Mockito.anyString()))
                    .thenReturn(expectedHechos);

            // Act
            fuenteService.crearFuente(dtoFuente);

            // Assert
            Mockito.verify(mockFuenteRepository).save(mockFuente);
            Mockito.verify(mockHechoRepository).save(expectedHechos.get(0));
        }

    }

}