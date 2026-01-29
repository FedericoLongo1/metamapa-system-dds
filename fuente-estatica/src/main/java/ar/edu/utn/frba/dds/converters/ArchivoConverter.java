package ar.edu.utn.frba.dds.converters;

import ar.edu.utn.frba.dds.models.entities.archivos.Archivo;
import ar.edu.utn.frba.dds.models.entities.archivos.ArchivoBuilder;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.springframework.beans.factory.annotation.Value;
import java.util.List;

@Converter(autoApply = true)
public class ArchivoConverter implements AttributeConverter<Archivo, String> {

  @Value("${hechos.upload-dir}")
  private String uploadDir;

  @Override
  public String convertToDatabaseColumn(Archivo archivo) {
    List<String> dirs = List.of(archivo.getPath().split("\\\\"));
   return dirs.get(dirs.size() - 1);
    // return archivo.getPath();
  }

  @Override
  public Archivo convertToEntityAttribute(String s) {
    String targetPath = uploadDir + "\\" + s;
    String path = System.getProperty("user.dir") + "\\" + targetPath;

    return ArchivoBuilder.crearArchivo(path);
  }
}
