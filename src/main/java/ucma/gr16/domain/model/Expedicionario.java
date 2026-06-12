package ucma.gr16.domain.model;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.EXISTING_PROPERTY,
        property = "tipoExpedicionario",
        visible = true
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = Alpinista.class, name = "ALPINISTA"),
        @JsonSubTypes.Type(value = Sanitario.class, name = "MEDICO")
})
public abstract class Expedicionario {

    private Dni dni;
    private String nombre;
    private String apellido1;
    private String apellido2;
    private TipoExpedicionario tipoExpedicionario;
    private Experiencia experiencia;

    public String getApellidos() {
        return apellido1 + " " + apellido2;
    }
}
