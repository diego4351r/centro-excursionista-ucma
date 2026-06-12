package ucma.gr16.domain.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.EqualsAndHashCode;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Sanitario extends Expedicionario {

    private boolean colegiado;
}
