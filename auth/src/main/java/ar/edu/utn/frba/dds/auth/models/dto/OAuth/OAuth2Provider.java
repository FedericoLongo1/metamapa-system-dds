package ar.edu.utn.frba.dds.auth.models.dto.OAuth;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OAuth2Provider {
  private String clientId;
  private String jwksUri;
}