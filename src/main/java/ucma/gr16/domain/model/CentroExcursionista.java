package ucma.gr16.domain.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CentroExcursionista {

    private String nombre;
    private List<Montania> montanias = new ArrayList<>();
    private List<Expedicion> expediciones = new ArrayList<>();
    private List<Expedicionario> expedicionarios = new ArrayList<>();

    public void addMontania(Montania montania) {
        this.montanias.add(montania);
    }

    public void addExpedicion(Expedicion expedicion) {
        this.expediciones.add(expedicion);
    }

    public void addExpedicionario(Expedicionario expedicionario) {
        this.expedicionarios.add(expedicionario);
    }
}