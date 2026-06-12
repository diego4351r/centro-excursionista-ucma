package ucma.gr16.domain.repository;

import ucma.gr16.domain.model.Expedicionario;

import java.util.List;

public interface ExpedicionarioRepository {
    List<Expedicionario> findAlpinistasQueAlcanzaronCima(String nombreMontania);

}
