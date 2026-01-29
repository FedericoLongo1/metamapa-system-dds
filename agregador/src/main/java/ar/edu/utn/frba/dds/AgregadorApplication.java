package ar.edu.utn.frba.dds;

import ar.edu.utn.frba.dds.models.repositories.IColeccionRepository;
import ar.edu.utn.frba.dds.services.IColeccionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class AgregadorApplication {

  public static void main(String[] args) {
    SpringApplication.run(AgregadorApplication.class, args);
    System.out.println("Directorio actual: " + System.getProperty("user.dir"));
  }

}
