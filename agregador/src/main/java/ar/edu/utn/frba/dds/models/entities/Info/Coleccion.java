package ar.edu.utn.frba.dds.models.entities.Info;


import ar.edu.utn.frba.dds.models.entities.Fuente.Fuente;
import ar.edu.utn.frba.dds.models.entities.Info.criterios.CriterioColeccion;
import ar.edu.utn.frba.dds.models.entities.Info.criterios.Respuesta;
import ar.edu.utn.frba.dds.models.entities.TemplateConsenso.Consenso;
import ar.edu.utn.frba.dds.models.entities.TemplateConsenso.Default;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder

@Entity
@Table(name = "coleccion")
public class Coleccion {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private String handle;

  @Column(name = "titulo")
  private String titulo;

  @Column(name = "descripcion")
  private String descripcion;

  @Column(name= "portada")
  private String path;

  @ManyToMany(cascade = CascadeType.REFRESH)
  @JoinTable(
      name = "hechos_coleccion",
      joinColumns = @JoinColumn(name = "id_coleccion"),
      inverseJoinColumns = @JoinColumn(name = "id_hecho")
  )
  private List<Hecho> hechos;

  @ManyToMany(cascade = CascadeType.REFRESH)
  @JoinTable(
      name = "hechos_consensuados_coleccion",
      joinColumns = @JoinColumn(name = "id_coleccion"),
      inverseJoinColumns = @JoinColumn(name = "id_hecho")
  )
  private List<Hecho> hechosConsensuados;

  @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
  @JoinColumn(name = "coleccion_id", referencedColumnName = "handle")
  private List<CriterioColeccion> criteriosDePertenencia = new ArrayList<>();

  @ManyToMany(cascade = CascadeType.REFRESH)
  @JoinTable(
      name = "fuentes_coleccion",
      joinColumns = @JoinColumn(name = "id_coleccion"),
      inverseJoinColumns = @JoinColumn(name = "id_fuente")
  )
  private List<Fuente> fuentes;

  @ManyToOne(cascade = CascadeType.ALL)
  @JoinColumn(name = "id_consenso", referencedColumnName = "id")
  private Consenso consenso;
  // Con esta forma de mapeo, se crea una tabla con valores repetidos en los nombres de los algoritmos

    //Constructor de la coleccion, inicializo la lista de hechos vacia

    public static Coleccion of(String titulo, String descripcion){
        return Coleccion
            .builder()
            .titulo(titulo)
            .descripcion(descripcion)
            .criteriosDePertenencia(new ArrayList<>())
            .hechos(new ArrayList<>())
            .hechosConsensuados(new ArrayList<>())
            .fuentes(new ArrayList<>())
            .consenso(new Default())
            .build();
    }

    public static Coleccion of(String titulo, String descripcion, List<CriterioColeccion> criterios) {
        return Coleccion
            .builder()
            .titulo(titulo)
            .descripcion(descripcion)
            .criteriosDePertenencia(new ArrayList<>(criterios))
            .hechos(new ArrayList<>())
            .hechosConsensuados(new ArrayList<>())
            .fuentes(new ArrayList<>())
            .consenso(new Default())
            .build();
    }
    
    
    // Lo pensamos como un metodo que le pasas los hechos del repositorio de hechos
    public void agregarHechos(List<Hecho> hechos){
      this.hechos.clear();

      // Simplemente filtra la lista usando tu método 'pertenece' (que ya tiene la lógica correcta)
      List<Hecho> hechosFiltrados = hechos.stream()
              .filter(this::pertenece) // Llama a pertenece(hecho)
              .toList();

      this.hechos.addAll(hechosFiltrados);
    }

    public void agregarHecho(Hecho hecho){
        hechos.add(hecho);
    }

    public void eliminarHecho(Hecho hecho){
    hechos.remove(hecho);
  }

  public List<Hecho> obtenerHechos() {
    return hechos.stream()
        .filter(Hecho::getVigente)
        .collect(Collectors.toList());
  }

  public List<Hecho> obtenerHechosConsensuados() {
      return hechosConsensuados.stream()
          .filter(Hecho::getVigente)
          .collect(Collectors.toList());
  }

    public void actualizarHechos(List<Hecho> hechos){
        hechos = hechos.stream().filter(h -> fuentes.contains(h.getFuente())).filter(this::pertenece).toList();
        this.hechos.clear();
        this.hechos.addAll(hechos);
    }
    /*
    public boolean pertenece(Hecho hecho){
        return criteriosDePertenencia.stream().allMatch(criterio -> criterio.cumpleCriterio(hecho));
    }

     */
    public boolean pertenece(Hecho hecho){
      if (criteriosDePertenencia == null || criteriosDePertenencia.isEmpty()) {
        return true;
      }

      return criteriosDePertenencia.stream().allMatch(criterioCol -> this.cumpleHechoCon(criterioCol,hecho));
    }
    private boolean cumpleHechoCon(CriterioColeccion criterioCol, Hecho hecho){
      if(criterioCol == null) return false;
      Criterio logicaCriterio = criterioCol.getCriterio();
      List<Respuesta> respuestas = criterioCol.getRespuestas();

      if (logicaCriterio == null || respuestas == null) {
        return false;
      }

      return logicaCriterio.cumpleCriterio(hecho, respuestas);
    }
  public void setCriteriosDePertenencia(List<CriterioColeccion> criteriosDePertenencia){ // <-- CAMBIADO
    this.criteriosDePertenencia.clear();
    this.criteriosDePertenencia.addAll(criteriosDePertenencia);
  }

    public void cambiarFuentes(List<Fuente> fuentes){
      this.fuentes.clear();
      this.fuentes.addAll(fuentes);

      List<Hecho> hechosNuevos = fuentes.stream()
          .flatMap(f -> f.getHechos().stream())
          .toList();

      this.agregarHechos(hechosNuevos);
    }

    public void actualizarHechosConsensuados(){
      this.hechosConsensuados.clear();
      this.hechosConsensuados.addAll(this.consenso.ejecutarAlgoritmo(this.fuentes, this.hechos));
    }



}
