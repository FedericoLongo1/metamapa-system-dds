package ar.edu.utn.frba.dds.models.entities.Lugar;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor

@Entity
@Table(name = "provincia")
public class Provincia {

  public Provincia(String nombre){
    this.nombre = nombre;
  }

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String nombre;
  private String abreviatura;

  @ManyToOne
  @JoinColumn(name = "id_pais", referencedColumnName = "id")
  private Pais pais;

  @OneToMany(mappedBy = "provincia")
  private List<Localidad> localidades = new ArrayList<>();


}
