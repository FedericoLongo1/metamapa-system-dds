package ar.edu.utn.frba.dds.models.entities.archivos;

import ar.edu.utn.frba.dds.models.entities.Hecho;
import ar.edu.utn.frba.dds.models.entities.adapters.CSVAdapter;
import lombok.Getter;
import java.util.ArrayList;
import java.util.List;

@Getter
public class ArchivoCSV implements Archivo {
  private String path;
  private final String extension = "csv";
  private List<Hecho> hechos;

  public ArchivoCSV(String path) {
    this.path = path;
    this.hechos = new ArrayList<>();
  }

  @Override
  public List<Hecho> leerArchivo(){
    this.hechos.clear();

    this.hechos.addAll(CSVAdapter.read(this.path)
        .stream()
        .map(Hecho::of)
        .toList());

    return this.getHechos();
  }

  @Override
  public List<Hecho> obtenerHechos() {
    return this.getHechos()
        .stream()
        .filter(Hecho::getVigente)
        .toList();
  }

  @Override
  public String getPath(){
    return this.path;
  }

}
