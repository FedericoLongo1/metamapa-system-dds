package ar.edu.utn.frba.dds.services.entities;


import static org.mockito.Mockito.mock;

import ar.edu.utn.frba.dds.models.dto.input.ColeccionDTO;
import ar.edu.utn.frba.dds.models.dto.input.FiltroDTO;
import ar.edu.utn.frba.dds.models.entities.Fuente.Fuente;
import ar.edu.utn.frba.dds.models.entities.Fuente.FuenteBuilder;
import ar.edu.utn.frba.dds.models.entities.Info.Coleccion;
import ar.edu.utn.frba.dds.models.entities.Info.Hecho;
import ar.edu.utn.frba.dds.models.dto.output.HechoDTO;
import ar.edu.utn.frba.dds.models.repositories.ICriterioRepository;
import ar.edu.utn.frba.dds.models.repositories.IFuenteRepository;
import ar.edu.utn.frba.dds.models.repositories.impl.ColeccionRepository;
import ar.edu.utn.frba.dds.models.repositories.impl.CriterioRepository;
import ar.edu.utn.frba.dds.models.repositories.impl.FuenteRepository;
import ar.edu.utn.frba.dds.models.repositories.impl.HechoRepository;
import ar.edu.utn.frba.dds.services.IColeccionService;
import ar.edu.utn.frba.dds.services.impl.ColeccionService;
import ar.edu.utn.frba.dds.models.entities.TemplateConsenso.MayoriaSimple;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@SpringBootTest
public class ColeccionesTest {
  /*
  private IColeccionService coleccionService;
  private Coleccion coleccion;

  private Hecho hecho1;
  private Hecho hecho2;
  private Hecho hecho3;
  private Hecho hecho4;
  private Hecho hecho5;
  private HechoDTO hechoDTO;
  private ColeccionRepository coleccionRepository;
  private HechoRepository hechoRepository;
  private FuenteRepository fuenteRepository;
  private CriterioRepository criterioRepository;
  private Fuente fuente;


  @BeforeEach
  public void init(){
    fuente = FuenteBuilder.build("hola123", "estatica");
    this.coleccion = Coleccion.of("Coleccion prueba", "Esto es una prueba");
    this.hecho1 = Hecho.of(1,"Caída de aeronave impacta en Olavarría",
        "Grave caída de aeronave ocurrió en las inmediaciones de Olavarría, Buenos Aires. El incidente provocó pánico entre los residentes locales. Voluntarios de diversas organizaciones se han sumado a las tareas de auxilio."
    , "Caída de aeronave", -36.868375, -60.343297, LocalDate.parse("29/11/2001", DateTimeFormatter.ofPattern("dd/MM/yyyy")), fuente);
    this.hecho2 = Hecho.of(2, "Serio incidente: Accidente con maquinaria industrial en Chos Malal, Neuquén",
        "Un grave accidente con maquinaria industrial se registró en Chos Malal, Neuquén. El incidente dejó a varios sectores sin comunicación. Voluntarios de diversas organizaciones se han sumado a las tareas de auxilio"
        , "Accidente con maquinaria industrial", -37.345571, -70.241485, LocalDate.parse("16/08/2001", DateTimeFormatter.ofPattern("dd/MM/yyyy")), fuente);
    this.hecho3 = Hecho.of(3,"Caída de aeronave impacta en Venado Tuerto, Santa Fe",
        "Grave caída de aeronave ocurrió en las inmediaciones de Venado Tuerto, Santa Fe. El incidente destruyó viviendas y dejó a familias evacuadas. Autoridades nacionales se han puesto a disposición para brindar asistencia."
        , "Caída de aeronave", -33.768051, -61.921032, LocalDate.parse("08/08/2008", DateTimeFormatter.ofPattern("dd/MM/yyyy")), fuente);
    this.hecho4 = Hecho.of(4,"Accidente en paso a nivel deja múltiples daños en Pehuajó, Buenos Aire",
        "Grave accidente en paso a nivel ocurrió en las inmediaciones de Pehuajó, Buenos Aires. El incidente generó preocupación entre las autoridades provinciales. El Ministerio de Desarrollo Social está brindando apoyo a los damnificados."
        , "Accidente en paso a nivel", -35.855811, -61.940589, LocalDate.parse("27/01/2020", DateTimeFormatter.ofPattern("dd/MM/yyyy")), fuente);
    this.hecho5 = Hecho.of(5, "Devastador Derrumbe en obra en construcción afecta a Presidencia Roque Sáenz Peña",
        "Un grave derrumbe en obra en construcción se registró en Presidencia Roque Sáenz Peña, Chaco. El incidente generó preocupación entre las autoridades provinciales. El intendente local se ha trasladado al lugar para supervisar las operaciones."
        , "Derrumbe en obra en construcción", -26.780008, -60.458782, LocalDate.parse("04/06/2016", DateTimeFormatter.ofPattern("dd/MM/yyyy")), fuente);

    this.coleccionRepository = new ColeccionRepository();
    this.hechoRepository = new HechoRepository();
    this.fuenteRepository = new FuenteRepository();
    this.criterioRepository = new CriterioRepository();
    this.coleccionService = new ColeccionService(coleccionRepository,  hechoRepository,  fuenteRepository, criterioRepository);

    this.coleccionService.crearColeccion("coleccion 1", "aca se categorizan los hechos", List.of("es vigente"));
   this.coleccion = this.coleccionRepository.coleccionPorHandle("1");
    this.hechoRepository.save(this.hecho1);
    coleccion.agregarHecho(this.hecho1);

  }

  @DisplayName("Coleccion instanciada correctamente")
  @Test
  public void instanciarColeccion(){


   Coleccion miColeccion = this.coleccionRepository.coleccionPorHandle("1");
    Assertions.assertEquals("coleccion 1", miColeccion.getTitulo());
    Assertions.assertEquals( "aca se categorizan los hechos", miColeccion.getDescripcion());
    Assertions.assertEquals(1, miColeccion.getHechos().size());
  }

  @DisplayName("Agregar Hecho a una coleccion")
  @Test
  public void agregarHechoAColeccion(){
    Coleccion miColeccion = this.coleccionRepository.coleccionPorHandle("1");
    Assertions.assertEquals(hecho1, miColeccion.getHechos().get(0));
  }

  @DisplayName("Visualizador puede ver los hechos asociados a una coleccion")
  @Test
  public void verHechosDeUnaColeccion(){
    Coleccion miColeccion = this.coleccionRepository.coleccionPorHandle("1");
    miColeccion.agregarHecho(this.hecho2);

    System.out.println(this.coleccionService.devolverHechosDeUnaColeccion("1",  false));
    Assertions.assertTrue(miColeccion.getHechos().contains(this.hecho1));
    Assertions.assertTrue(miColeccion.getHechos().contains(this.hecho2));
  }

  @DisplayName("DTOHechoOutput creado a partir de un Hecho")
  @Test
  public void crearDTOHechoOutputConHecho(){
    this.hechoDTO = HechoDTO.of(this.hecho1);
    Assertions.assertNotNull(this.hechoDTO);
  }

  @DisplayName("filtrar hecho por texto")
  @Test
  public void filtrarHechoPorTexto(){
    Hecho unHecho = new Hecho();
    Hecho otroHecho = new Hecho();

    unHecho.setTitulo("Juan castro");
    otroHecho.setTitulo("Juan castro perdio 7 de sus ultimos 6 partidos");

    FiltroDTO filtro = new FiltroDTO();

    filtro.setTitulo("Juan castro");

    boolean resultado1 = coleccionService.cumpleFiltro(unHecho, filtro);
    boolean resultado2 = coleccionService.cumpleFiltro(otroHecho, filtro);

    Assertions.assertTrue(resultado1);
    Assertions.assertTrue(resultado2);
  }

  @DisplayName("filtrar hecho por fecha")
  @Test
  public void filtrarHechoPorFecha(){
    Hecho unHecho = new Hecho();
    Hecho otroHecho = new Hecho();

    unHecho.setFechaDelAcontecimiento(LocalDate.parse("16/06/2024", DateTimeFormatter.ofPattern("dd/MM/yyyy")));
    otroHecho.setFechaDelAcontecimiento(LocalDate.parse("16/06/2023", DateTimeFormatter.ofPattern("dd/MM/yyyy")));

    unHecho.setFechaDelAcontecimiento(LocalDate.of(2024,6,16));

    FiltroDTO filtro = new FiltroDTO();

    filtro.setFechaDelAcontecimiento("16/06/2024");

    boolean resultado1 = coleccionService.cumpleFiltro(unHecho, filtro);
    boolean resultado2 = coleccionService.cumpleFiltro(otroHecho, filtro);

    Assertions.assertTrue(resultado1);
    Assertions.assertFalse(resultado2);
  }


  @DisplayName("Actualizar Colecciones cada una hora")
  @Test
  public void coleccionesActualizadasCadaCiertoTiempo(){
    Coleccion miColeccion = this.coleccionRepository.coleccionPorHandle("1");

    IFuenteRepository mockFuenteRepository = Mockito.mock(IFuenteRepository.class);
    ICriterioRepository mockCriterioRepository = Mockito.mock(ICriterioRepository.class);
    WebClient mockWebClient = Mockito.mock(WebClient.class);

    Fuente mockFuente = Mockito.mock(Fuente.class);

    Hecho hechoNuevo = Hecho.of(
            1,
            "Nuevo hecho actualizado",
            "Descripción actualizada",
            "Categoría test",
            -34.0,
            -58.0,
            LocalDate.now(),
            this.fuente
    );


    Mockito.when(mockFuenteRepository.obtenerTodas())
            .thenReturn(List.of(mockFuente));
    Mockito.when(mockFuente.buscarHechosActualizadosRecientemente(Mockito.any()))
            .thenReturn(List.of(hechoNuevo));


    ColeccionService servicioConMocks = new ColeccionService(
            coleccionRepository,
            hechoRepository,
            mockFuenteRepository,
            mockCriterioRepository
    );
    servicioConMocks.setWebClient(mockWebClient);


    servicioConMocks.actualizarColecciones();


    Assertions.assertTrue(
            miColeccion.getHechos().stream()
                    .anyMatch(h -> h.getTitulo().equals("Nuevo hecho actualizado"))
    );

    Assertions.assertEquals("Nuevo hecho actualizado", hechoRepository.obtenerHechos().get(0).getTitulo());

  }

  @DisplayName("Obtener todos los hechos de una coleccion")
  @Test
  public void obtenerTodosLosHechosDeUnaColeccion(){
    coleccion.agregarHecho(hecho2);
    coleccion.agregarHecho(hecho3);
    hecho2.cambiarVigencia(false);

  List<HechoDTO> lista = coleccionService.obtenerTodosLosHechosDeColeccion("1");

  Assertions.assertEquals(3, lista.size());
  }


  @DisplayName("Modificar Fuentes de una coleccion")
  @Test
  public void modificarFuentesDeUnaColeccion() {
    Fuente fuente1 = mock(Fuente.class);
    Fuente fuente2 = mock(Fuente.class);
    Mockito.when(fuente1.getHechos()).thenReturn(List.of(hecho1, hecho2, hecho3));
    Mockito.when(fuente2.getHechos()).thenReturn(List.of(hecho4, hecho5));

    fuenteRepository.cargarFuente(fuente1);
    fuenteRepository.cargarFuente(fuente2);

    coleccionService.modificarFuenteDeColeccion("1", List.of(1,2));

    Assertions.assertEquals(5, coleccion.obtenerHechos().size());
    Assertions.assertEquals(2, coleccion.getFuentes().size());

    coleccionService.modificarFuenteDeColeccion("1", List.of(1));

    Assertions.assertEquals(3, coleccion.obtenerHechos().size());
    Assertions.assertEquals(1, coleccion.getFuentes().size());
  }


  @DisplayName("Crear una coleccion desde API administrativa")
  @Test
  public void crearColeccionAdmin(){

    coleccionService.crearColeccion("otra coleccion", "lorem ipsum dolor sit amet", List.of("es vigente"));
    Assertions.assertEquals(2, coleccionRepository.getColecciones().size());
  }

  @DisplayName("Ver todas las colecciones")
  @Test
  public void verTodasLasColecciones(){
    coleccionService.crearColeccion("otra coleccion", "lorem ipsum dolor sit amet", List.of("es vigente"));
    System.out.println(coleccionService.obtenerColecciones(null));
  }

  @DisplayName("Ver una coleccion")
  @Test
  public void verUnaColecciones(){
    coleccionService.crearColeccion("otra coleccion", "lorem ipsum dolor sit amet", List.of("es vigente"));
    System.out.println(coleccionService.obtenerColecciones("1"));
  }

  @DisplayName("Actualizar una coleccion desde API administrativa")
  @Test
  public void actualizarColeccionAdmin(){

    ColeccionDTO modificaciones = new ColeccionDTO();

    modificaciones.setTitulo("Nuevo titulo");
    modificaciones.setDescripcion("Nueva descripcion");
    modificaciones.setCriteriosDePertenencia(List.of("es vigente"));

    coleccionService.crearColeccion("otra coleccion", "lorem ipsum dolor sit amet", List.of("es vigente"));
    coleccionService.actualizarColeccion("1",modificaciones);

    Assertions.assertEquals("Nuevo titulo", coleccionRepository.coleccionPorHandle("1").getTitulo());

  }


  @DisplayName("Eliminar una coleccion desde API administrativa")
  @Test
  public void eliminarColeccionAdmin(){

    coleccionService.eliminarColeccion("1");
    Assertions.assertEquals(0, coleccionRepository.getColecciones().size());

  }





*/
}
