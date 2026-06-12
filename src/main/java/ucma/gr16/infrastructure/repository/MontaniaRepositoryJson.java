package ucma.gr16.infrastructure.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import ucma.gr16.domain.model.Montania;
import ucma.gr16.domain.repository.MontaniaRepository;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class MontaniaRepositoryJson implements MontaniaRepository {

    private final List<Montania> montanias;

    public MontaniaRepositoryJson() {
        this.montanias = loadMontaniasFromJson();
    }

    private List<Montania> loadMontaniasFromJson() {
        ObjectMapper mapper = new ObjectMapper();

        try (InputStream is = getClass().getResourceAsStream("/data/montanias.json")) {

            if (is == null) {
                System.err.println("❌ No se encontró el archivo montanias.json en resources/data/");
                return Collections.emptyList();
            }

            return mapper.readValue(is, new TypeReference<List<Montania>>() {});
        } catch (IOException e) {
            System.err.println("❌ Error leyendo montanias.json: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    @Override
    public List<Montania> findAll() {
        return Collections.unmodifiableList(montanias);
    }

    @Override
    public Optional<Montania> findByNombre(String nombre) {
        return montanias.stream()
                .filter(m -> m.getNombre().equalsIgnoreCase(nombre))
                .findFirst();
    }

    @Override
    public List<Montania> findByAltitudMinima(int altitud) {
        return montanias.stream()
                .filter(m -> m.getAltitud() >= altitud)
                .toList();
    }
}
