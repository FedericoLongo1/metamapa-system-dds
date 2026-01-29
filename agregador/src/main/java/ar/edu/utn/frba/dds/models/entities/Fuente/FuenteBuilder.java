package ar.edu.utn.frba.dds.models.entities.Fuente;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class FuenteBuilder {

  public static Fuente build(String url, String origen) {

    TipoFuente tipoFuente = TipoFuente.valueOf(origen.toUpperCase());

      return switch (tipoFuente) {
          case PROXY -> FuenteProxy.of(url, tipoFuente);
          case DINAMICA -> FuenteDinamica.of(url, tipoFuente);
          case ESTATICA -> FuenteEstatica.of(url, tipoFuente);
          default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No existe este tipo de fuente en el sistema");
      };
  }
}
