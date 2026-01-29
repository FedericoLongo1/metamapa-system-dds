package ar.edu.utn.frba.dds.models.entities.Lugar;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor

@Entity
@Table(name = "pais")
public class Pais {

  public Pais(String nombre, String abreviatura){
    this.nombre = nombre;
    this.abreviatura = abreviatura;
  }

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String nombre;
  private String abreviatura;

  @OneToMany(mappedBy = "pais")
  private List<Provincia> provincias = new ArrayList<>();
}

