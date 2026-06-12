package ucma.gr16.infrastructure.repository;

import ucma.gr16.domain.model.Alpinista;
import ucma.gr16.domain.model.Expedicion;
import ucma.gr16.domain.model.Expedicionario;
import ucma.gr16.domain.repository.ExpedicionRepository;

import java.util.List;
import java.util.Optional;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.InputStream;

public class ExpedicionRepositoryJson implements ExpedicionRepository {

    private final List<Expedicion> data;

    public ExpedicionRepositoryJson() {
        try {
            ObjectMapper mapper = new ObjectMapper();

            InputStream is = getClass().getResourceAsStream("/data/expediciones.json");
            if (is == null) {
                throw new RuntimeException("No se encontró el fichero expediciones.json en /data/");
            }

            this.data = mapper.readValue(
                    is,
                    new TypeReference<List<Expedicion>>() {}
            );

        } catch (Exception e) {
            throw new RuntimeException("Error cargando expediciones.json", e);
        }
    }

    @Override
    public List<Expedicion> findAll() {
        return List.copyOf(data);
    }

    @Override
    public Optional<Expedicion> findById(String id) {
        return data.stream()
                .filter(e -> e.getIdExpedicion().equalsIgnoreCase(id))
                .findFirst();
    }

    // ============================================================
    // CASO DE USO 1:
    // Consulta de alpinistas que alcanzaron la cima de una montaña
    // ============================================================

    @Override
    public List<Expedicionario> findAlpinistasQueAlcanzaronCima(String nombreMontania) {

        return data.stream()
                .filter(exp -> exp.getMontania().getNombre().equalsIgnoreCase(nombreMontania))
                .flatMap(exp -> exp.getExpedicionarios().stream())
                .filter(e -> e instanceof Alpinista)
                .filter(e -> e.getExperiencia() != null)
                .toList();
    }

    // ============================================================
    // CASO DE USO 2:
    // Consulta de participantes por expedición
    // ============================================================

    @Override
    public List<Expedicionario> findParticipantesByExpedicionId(String idExpedicion) {
        return findById(idExpedicion)
                .map(Expedicion::getExpedicionarios)
                .orElse(List.of());
    }
}