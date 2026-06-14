package ucma.gr16.application.service;


import com.fasterxml.jackson.databind.ObjectMapper;
import ucma.gr16.domain.model.Expedicion;
import ucma.gr16.domain.model.Expedicionario;
import ucma.gr16.domain.repository.ExpedicionRepository;

import java.io.IOException;
import java.nio.file.Path;
import java.util.*;

public class ExpedicionService {

    private final ExpedicionRepository expedicionRepo;
    private final List<Expedicion> expediciones;
    private final ObjectMapper mapper = new ObjectMapper();
    private final Path jsonPath;

    public ExpedicionService(ExpedicionRepository expedicionRepo, Path jsonPath) {
        this.expedicionRepo = expedicionRepo;
        this.jsonPath = jsonPath;
        this.expediciones = new ArrayList<>(expedicionRepo.findAll());
    }

    public List<Expedicion> findAll() {
        return Collections.unmodifiableList(expediciones);
    }

    public Optional<Expedicion> findById(String id) {
        return expediciones.stream()
                .filter(e -> e.getIdExpedicion() != null &&
                        e.getIdExpedicion().equalsIgnoreCase(id))
                .findFirst();
    }

    public Expedicion create(Expedicion nueva) {
        expediciones.add(nueva);
        guardarCambios();
        return nueva;
    }

    public Expedicion update(Expedicion actualizada) {
        String id = actualizada.getIdExpedicion();
        if (id != null) {
            expediciones.removeIf(e ->
                    id.equalsIgnoreCase(e.getIdExpedicion()));
        }
        expediciones.add(actualizada);
        guardarCambios();
        return actualizada;
    }

    public boolean deleteById(String id) {
        boolean removed = expediciones.removeIf(e ->
                e.getIdExpedicion() != null &&
                        e.getIdExpedicion().equalsIgnoreCase(id)
        );
        if (removed) {
            guardarCambios();
        }
        return removed;
    }

    private void guardarCambios() {
        try {
            mapper.writerWithDefaultPrettyPrinter()
                    .writeValue(jsonPath.toFile(), expediciones);
        } catch (IOException e) {
            throw new RuntimeException("Error guardando expediciones.json", e);
        }
    }

    public List<Expedicionario> getExpedicionesCima() {

        List<Expedicionario> resultado = new ArrayList<>();

        for (Expedicion expedicion : expediciones) {
            List<Expedicionario> coronadores = expedicion.getExpedicionariosCima();
            if (coronadores != null && !coronadores.isEmpty()) {
                resultado.addAll(coronadores);
            }
        }

        return resultado;
    }
    public List<Expedicionario> getExpedicionarios(String idExpedicion) {
        return findById(idExpedicion)
                .map(Expedicion::getExpedicionarios)
                .orElse(List.of());
    }

    public List<Expedicionario> getExpedicionariosCimaById(String idExpedicion) {

        Optional<Expedicion> expedicionOptional = findById(idExpedicion);

        if (expedicionOptional.isEmpty()) {
            return List.of();
        }

        Expedicion expedicion = expedicionOptional.get();

        return expedicion.getExpedicionariosCima();
    }
}