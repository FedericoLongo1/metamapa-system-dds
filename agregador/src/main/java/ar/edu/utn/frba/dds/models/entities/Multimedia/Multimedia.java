package ar.edu.utn.frba.dds.models.entities.Multimedia;


import ar.edu.utn.frba.dds.models.entities.Info.Hecho;
import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@Entity
@Table(name="multimedia")
public class Multimedia {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  @JoinColumn(name = "id_hecho", referencedColumnName = "id")
  @JsonBackReference
  private Hecho hecho;

  @Column(name="path")
  private String path;

  public Multimedia(String path){
    this.path = path;
  }

  public Multimedia(String path, Hecho hecho){
    this.path = path;
    this.hecho = hecho;
  }
}