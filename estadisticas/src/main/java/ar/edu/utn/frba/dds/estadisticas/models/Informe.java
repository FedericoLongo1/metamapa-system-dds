package ar.edu.utn.frba.dds.estadisticas.models;
import ar.edu.utn.frba.dds.estadisticas.models.repositories.IInformeRepository;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Getter

@Entity
@Table(name = "informes")
public class Informe {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  // Pregunta 1

  @Column(name="ProvConMasHechosDeColeccion",columnDefinition = "TEXT")
  @Convert(converter = MapToJsonConverter.class)
  private Map<String, Map<String,Integer>> hechosPorProvinciaDeCadaColeccion;

  // Pregunta 2
  @Column(name = "CatConMasHechos", columnDefinition = "TEXT")
  @Convert(converter = MapToJsonConverter.class)
  private Map<String, Long> categoriaConMasHechos;

  // Pregunta 3
  @Column(name="ProvConMasHechosDeCat",columnDefinition = "TEXT")
  @Convert(converter = MapToJsonConverter.class)
  private Map<String, Map<String,Integer>> hechosPorProvinciaDeCadaCategoria;

  // Pregunta 4
  @Column(name="HoraConMasHechosDeCat",columnDefinition = "TEXT")
  @Convert(converter = MapToJsonConverter.class)
  private Map<String, Map<Integer,Integer>> hechosPorHoraDeCadaCategoria;

  // Pregunta 5
  @Column(name = "CantidadSolicitudesDeSpam")
  private Integer cantidadDeSolicitudesSpam;


  public void registrarHechosPorProvinciaDeCadaColeccion(Map<String, Map<String,Integer>> hechosPorProvinciaDeCadaColeccion) {
    this.hechosPorProvinciaDeCadaColeccion = hechosPorProvinciaDeCadaColeccion;
  }

  public void registrarHechosPorProvinciaDeCadaCategoria(Map<String, Map<String,Integer>> hechosPorProvinciaDeCadaCategoria) {
    this.hechosPorProvinciaDeCadaCategoria = hechosPorProvinciaDeCadaCategoria;
  }

  public void registrarCategoriaConMasHechos(Map<String,Long> categoriaConMasHechos) {
    this.categoriaConMasHechos = categoriaConMasHechos;
  }

  public void registrarCantidadDeSolicitudesSpam(Integer cantidadDeSolicitudesSpam){
    this.cantidadDeSolicitudesSpam = cantidadDeSolicitudesSpam;
  }

  public void registrarhechosPorHora(Map<String, Map<Integer,Integer>> hechosPorHoraDeCadaCategoria){
    this.hechosPorHoraDeCadaCategoria = hechosPorHoraDeCadaCategoria;
  }


}
