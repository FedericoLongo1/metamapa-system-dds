package ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Solicitud;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
//TODO: Pasar archivos multimedia
//TODO: Agregar identificadores para archivos
@Entity
@Table(name="multimedia_solicitud")
public class MultimediaSolicitud {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name="path")
  private String path;

  public MultimediaSolicitud(String path){
    this.path = path;
  }
}