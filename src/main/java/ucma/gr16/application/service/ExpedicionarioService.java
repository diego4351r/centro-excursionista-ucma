package ucma.gr16.application.service;


import com.fasterxml.jackson.databind.ObjectMapper;
import ucma.gr16.domain.model.Expedicionario;
import ucma.gr16.domain.model.Experiencia;
import ucma.gr16.domain.model.TipoExpedicionario;
import ucma.gr16.domain.repository.ExpedicionarioRepository;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class ExpedicionarioService {

    private final ExpedicionarioRepository expedicionarioRepo;
    private final List<Expedicionario> expedicionarios;
    private final ObjectMapper mapper = new ObjectMapper();
    private final Path jsonPath;

    public ExpedicionarioService(ExpedicionarioRepository expedicionarioRepo, Path jsonPath) {
        this.expedicionarioRepo = expedicionarioRepo;
        this.jsonPath = jsonPath;
        this.expedicionarios = new ArrayList<>(expedicionarioRepo.findAll());
    }

    public List<Expedicionario> findAll() {
        return Collections.unmodifiableList(expedicionarios);
    }

    public Optional<Expedicionario> findByDni(String dni) {
        return expedicionarios.stream()
                .filter(e -> e.getDni() != null &&
                        e.getDni().getNum().equalsIgnoreCase(dni))
                .findFirst();
    }

    public List<Expedicionario> findByTipo(TipoExpedicionario tipo) {
        return expedicionarios.stream()
                .filter(e -> e.getTipoExpedicionario() == tipo)
                .toList();
    }

    public List<Expedicionario> findByExperiencia(Experiencia experiencia) {
        return expedicionarios.stream()
                .filter(e -> e.getExperiencia() == experiencia)
                .toList();
    }

    public Expedicionario create(Expedicionario nuevo) {
        expedicionarios.add(nuevo);
        guardarCambios();
        return nuevo;
    }

    public Expedicionario update(Expedicionario actualizado) {
        String dni = actualizado.getDni() != null ? actualizado.getDni().getNum() : null;
        if (dni != null) {
            expedicionarios.removeIf(e -> e.getDni() != null &&
                    e.getDni().getNum().equalsIgnoreCase(dni));
        }
        expedicionarios.add(actualizado);
        guardarCambios();
        return actualizado;
    }

    public boolean deleteByDni(String dni) {
        boolean removed = expedicionarios.removeIf(e ->
                e.getDni() != null &&
                        e.getDni().getNum().equalsIgnoreCase(dni)
        );
        if (removed) {
            guardarCambios();
        }
        return removed;
    }

    private void guardarCambios() {
        try {
            mapper.writerWithDefaultPrettyPrinter()
                    .writeValue(jsonPath.toFile(), expedicionarios);
        } catch (IOException e) {
            throw new RuntimeException("Error guardando expedicionarios.json", e);
        }
    }
}