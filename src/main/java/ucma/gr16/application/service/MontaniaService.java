package ucma.gr16.application.service;


import com.fasterxml.jackson.databind.ObjectMapper;
import ucma.gr16.domain.model.Montania;
import ucma.gr16.domain.repository.MontaniaRepository;

import java.io.IOException;
import java.nio.file.Path;
import java.util.*;

public class MontaniaService {

    private final MontaniaRepository montaniaRepo;
    private final List<Montania> montanias;
    private final ObjectMapper mapper = new ObjectMapper();
    private final Path jsonPath;

    public MontaniaService(MontaniaRepository montaniaRepo, Path jsonPath) {
        this.montaniaRepo = montaniaRepo;
        this.jsonPath = jsonPath;

        // Carga inicial desde el repositorio JSON
        this.montanias = new ArrayList<>(montaniaRepo.findAll());
    }

    public List<Montania> findAll() {
        return Collections.unmodifiableList(montanias);
    }

    public Optional<Montania> findByNombre(String nombre) {
        return montanias.stream()
                .filter(m -> m.getNombre().equalsIgnoreCase(nombre))
                .findFirst();
    }

    public Montania create(Montania nueva) {
        montanias.add(nueva);
        guardarCambios();
        return nueva;
    }

    public Montania update(String nombreOriginal, Montania actualizada) {
        montanias.removeIf(m -> m.getNombre().equalsIgnoreCase(nombreOriginal));
        montanias.add(actualizada);
        guardarCambios();
        return actualizada;
    }


    public boolean delete(String nombre) {
        boolean removed = montanias.removeIf(m -> m.getNombre().equalsIgnoreCase(nombre));
        if (removed) guardarCambios();
        return removed;
    }

    private void guardarCambios() {
        try {
            mapper.writerWithDefaultPrettyPrinter()
                    .writeValue(jsonPath.toFile(), montanias);
        } catch (IOException e) {
            throw new RuntimeException("Error guardando montanias.json", e);
        }
    }
}