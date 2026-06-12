package ucma.gr16.domain.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Expedicion {

    private String idExpedicion;
    private Montania montania;
    private List<Expedicionario> expedicionarios = new ArrayList<>();
    private Sanitario sanitarioResponsable;

    public void addParticipante(Expedicionario expedicionario) {
        this.expedicionarios.add(expedicionario);
    }

    public List<Expedicionario> getExpedicionariosCima() {
        return expedicionarios.stream()
                .filter(e -> e.getExperiencia() != null) // placeholder lógico
                .toList();
    }
}