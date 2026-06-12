package ucma.gr16.domain.repository;

import ucma.gr16.domain.model.Montania;

import java.util.List;
import java.util.Optional;

public interface MontaniaRepository {

    List<Montania> findAll();

    Optional<Montania> findByNombre(String nombre);

    List<Montania> findByAltitudMinima(int altitud);
}