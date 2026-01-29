package ar.edu.utn.frba.dds.estadisticas.models;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.util.Map;

@Converter(autoApply = true)
public class MapToJsonConverter implements AttributeConverter<Map<?, ?>, String> {

  private final ObjectMapper objectMapper = new ObjectMapper();

  @Override
  public String convertToDatabaseColumn(Map<?, ?> attribute) {
    try {
      return objectMapper.writeValueAsString(attribute);
    } catch (Exception e) {
      throw new RuntimeException("Error convirtiendo Map a JSON", e);
    }
  }

  @Override
  public Map<?, ?> convertToEntityAttribute(String dbData) {
    try {
      return objectMapper.readValue(dbData, new TypeReference<Map<?, ?>>(){});
    } catch (Exception e) {
      throw new RuntimeException("Error convirtiendo JSON a Map", e);
    }
  }
}

