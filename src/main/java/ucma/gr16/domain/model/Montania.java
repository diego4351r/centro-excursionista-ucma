package ucma.gr16.domain.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Montania {

    private String nombre;
    private int altitud;
    private String descripcion;
}