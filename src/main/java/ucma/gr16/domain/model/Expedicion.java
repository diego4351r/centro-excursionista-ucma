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
    private List<String> expedicionariosCima;

    public void addParticipante(Expedicionario expedicionario) {
        this.expedicionarios.add(expedicionario);
    }

    public List<Expedicionario> getExpedicionariosCima() {
        if (expedicionariosCima == null || expedicionariosCima.isEmpty()) {
            return List.of();
        }

        return expedicionarios.stream()
                .filter(exp -> exp.getDni() != null &&
                        exp.getDni().getNum() != null &&
                        expedicionariosCima.contains(exp.getDni().getNum()))
                .toList();
    }

    public List<Expedicionario> getExpedicionarios() {

        if (expedicionarios == null || expedicionarios.isEmpty()) {
            return List.of();
        }

        return expedicionarios;
    }

}