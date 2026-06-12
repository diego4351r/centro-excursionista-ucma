package ucma.gr16.domain.repository;

import ucma.gr16.domain.model.Expedicionario;
import ucma.gr16.domain.model.Experiencia;
import ucma.gr16.domain.model.TipoExpedicionario;

import java.util.List;
import java.util.Optional;

public interface ExpedicionarioRepository {

    List<Expedicionario> findAll();

    Optional<Expedicionario> findByDni(String dni);

    List<Expedicionario> findByTipo(TipoExpedicionario tipo);

    List<Expedicionario> findByExperiencia(Experiencia experiencia);
}