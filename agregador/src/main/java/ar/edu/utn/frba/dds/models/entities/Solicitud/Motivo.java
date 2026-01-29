package ar.edu.utn.frba.dds.models.entities.Solicitud;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Lob;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor

@Embeddable
public class Motivo {
  @Lob
  @Column(name = "motivo", columnDefinition = "TEXT")
  private String contenido;
  public Motivo(String contenido){
    this.contenido = contenido;
  }

  public static boolean esAdecuadamenteFundado(Motivo motivo) {
    return motivo.contenido.length() >= 500;
  }

}
