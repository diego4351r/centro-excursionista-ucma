package ucma.gr16.infrastructure.repository;


import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import ucma.gr16.domain.model.Expedicionario;
import ucma.gr16.domain.model.Experiencia;
import ucma.gr16.domain.model.TipoExpedicionario;
import ucma.gr16.domain.repository.ExpedicionarioRepository;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class ExpedicionarioRepositoryJson implements ExpedicionarioRepository {

    private final List<Expedicionario> expedicionarios;

    public ExpedicionarioRepositoryJson() {
        this.expedicionarios = loadFromJson();
    }

    private List<Expedicionario> loadFromJson() {
        ObjectMapper mapper = new ObjectMapper();

        try (InputStream is = getClass().getResourceAsStream("/data/expedicionarios.json")) {

            if (is == null) {
                System.err.println("❌ No se encontró el archivo de expedicionarios.");
                return Collections.emptyList();
            }

            return mapper.readValue(is, new TypeReference<List<Expedicionario>>() {});
        } catch (IOException e) {
            System.err.println("❌ Error leyendo expedicionarios.json: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    @Override
    public List<Expedicionario> findAll() {
        return Collections.unmodifiableList(expedicionarios);
    }

    @Override
    public Optional<Expedicionario> findByDni(String dni) {
        return expedicionarios.stream()
                .filter(e -> e.getDni().getNum().equalsIgnoreCase(dni))
                .findFirst();
    }

    @Override
    public List<Expedicionario> findByTipo(TipoExpedicionario tipo) {
        return expedicionarios.stream()
                .filter(e -> e.getTipoExpedicionario() == tipo)
                .toList();
    }

    @Override
    public List<Expedicionario> findByExperiencia(Experiencia exp) {
        return expedicionarios.stream()
                .filter(e -> e.getExperiencia() == exp)
                .toList();
    }
}