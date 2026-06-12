package ucma.gr16.domain.repository;

import ucma.gr16.domain.model.Expedicion;
import ucma.gr16.domain.model.Expedicionario;

import java.util.List;
import java.util.Optional;

public interface ExpedicionRepository {

    List<Expedicion> findAll();

    Optional<Expedicion> findById(String id);

    List<Expedicionario> findAlpinistasQueAlcanzaronCima(String nombreMontania);

    List<Expedicionario> findParticipantesByExpedicionId(String idExpedicion);

    }