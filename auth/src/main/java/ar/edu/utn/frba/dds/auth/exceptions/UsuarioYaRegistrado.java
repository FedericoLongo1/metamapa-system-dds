package ar.edu.utn.frba.dds.auth.exceptions;

public class UsuarioYaRegistrado extends RuntimeException {
  public UsuarioYaRegistrado(String message) {
    super(message);
  }
}
