package ucma.gr16.infrastructure.gui;

import ucma.gr16.application.service.ExpedicionService;
import ucma.gr16.application.service.ExpedicionarioService;
import ucma.gr16.application.service.MontaniaService;
import ucma.gr16.domain.model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class ExpedicionView {

    private final Scanner scanner;
    private final ExpedicionService expedicionService;
    private final MontaniaService montaniaService;
    private final ExpedicionarioService expedicionarioService;

    public ExpedicionView(Scanner scanner,
                          ExpedicionService expedicionService,
                          MontaniaService montaniaService,
                          ExpedicionarioService expedicionarioService) {
        this.scanner = scanner;
        this.expedicionService = expedicionService;
        this.montaniaService = montaniaService;
        this.expedicionarioService = expedicionarioService;
    }

    public void mostrarMenu() {
        boolean salir = false;

        while (!salir) {
            System.out.println("\n=== GESTIÓN DE EXPEDICIONES ===");
            System.out.println("1. Listar expediciones");
            System.out.println("2. Ver detalles de una expedición");
            System.out.println("3. Crear nueva expedición");
            System.out.println("4. Actualizar expedición");
            System.out.println("5. Eliminar expedición");
            System.out.println("6. Mostrar expedicionarios que han coronado");
            System.out.println("0. Volver al menú principal");

            int opcion = leerEntero("Selecciona una opción: ");

            switch (opcion) {
                case 1 -> listarExpediciones();
                case 2 -> verExpedicion();
                case 3 -> crearExpedicion();
                case 4 -> actualizarExpedicion();
                case 5 -> eliminarExpedicion();
                case 6 -> mostrarExpedicionariosCima();
                case 7 -> mostrarExpedicionarios();
                case 0 -> salir = true;
                default -> System.out.println("Opción no válida.");
            }
        }
    }

    // ============================================================
    // 1. LISTAR
    // ============================================================

    private void listarExpediciones() {
        System.out.println("\n--- Expediciones ---");
        List<Expedicion> lista = expedicionService.findAll();

        if (lista.isEmpty()) {
            System.out.println("No hay expediciones registradas.");
            return;
        }

        lista.forEach(e -> {
            String montania = e.getMontania() != null ? e.getMontania().getNombre() : "N/A";
            int participantes = e.getExpedicionarios() != null ? e.getExpedicionarios().size() : 0;
            System.out.println("- " + e.getIdExpedicion() +
                    " | Montaña: " + montania +
                    " | Participantes: " + participantes);
        });
    }

    // ============================================================
    // 2. VER DETALLES
    // ============================================================

    private void verExpedicion() {
        String id = leerTexto("ID de la expedición: ");

        Optional<Expedicion> opt = expedicionService.findById(id);

        if (opt.isEmpty()) {
            System.out.println("No existe una expedición con ese ID.");
            return;
        }

        Expedicion e = opt.get();

        System.out.println("\n--- Detalles de la expedición ---");
        System.out.println("ID: " + e.getIdExpedicion());
        System.out.println("Montaña: " +
                (e.getMontania() != null ? e.getMontania().getNombre() : "N/A"));

        System.out.println("Sanitario responsable: " +
                (e.getSanitarioResponsable() != null
                        ? e.getSanitarioResponsable().getNombre() + " " +
                        e.getSanitarioResponsable().getApellidos()
                        : "N/A"));

        System.out.println("Participantes:");
        if (e.getExpedicionarios() == null || e.getExpedicionarios().isEmpty()) {
            System.out.println("  (sin participantes)");
        } else {
            e.getExpedicionarios().forEach(exp ->
                    System.out.println("  - " + exp.getNombre() + " " + exp.getApellidos())
            );
        }
    }

    // ============================================================
    // 3. CREAR
    // ============================================================

    private void crearExpedicion() {
        System.out.println("\n--- Crear nueva expedición ---");

        String id = leerTexto("ID de la expedición: ");

        if (expedicionService.findById(id).isPresent()) {
            System.out.println("Ya existe una expedición con ese ID.");
            return;
        }

        Montania montania = seleccionarMontania();
        if (montania == null) {
            System.out.println("No se puede crear la expedición sin montaña.");
            return;
        }

        Sanitario sanitario = seleccionarSanitarioResponsable();
        if (sanitario == null) {
            System.out.println("No se puede crear la expedición sin sanitario responsable.");
            return;
        }

        List<Expedicionario> participantes = seleccionarParticipantes();

        Expedicion nueva = new Expedicion();
        nueva.setIdExpedicion(id);
        nueva.setMontania(montania);
        nueva.setSanitarioResponsable(sanitario);
        nueva.setExpedicionarios(participantes);

        expedicionService.create(nueva);

        System.out.println("✔ Expedición creada correctamente.");
    }

    // ============================================================
    // 4. ACTUALIZAR
    // ============================================================

    private void actualizarExpedicion() {
        System.out.println("\n--- Actualizar expedición ---");
        String id = leerTexto("ID de la expedición a actualizar: ");

        Optional<Expedicion> opt = expedicionService.findById(id);

        if (opt.isEmpty()) {
            System.out.println("No existe una expedición con ese ID.");
            return;
        }

        Expedicion existente = opt.get();
        verResumenExpedicion(existente);

        // Cambiar montaña
        String cambiarMontania = leerTexto("¿Cambiar montaña? (s/n): ").trim().toLowerCase();
        if (cambiarMontania.equals("s") || cambiarMontania.equals("si") || cambiarMontania.equals("sí")) {
            Montania nuevaMontania = seleccionarMontania();
            if (nuevaMontania != null) {
                existente.setMontania(nuevaMontania);
            }
        }

        // Cambiar sanitario responsable
        String cambiarSanitario = leerTexto("¿Cambiar sanitario responsable? (s/n): ").trim().toLowerCase();
        if (cambiarSanitario.equals("s") || cambiarSanitario.equals("si") || cambiarSanitario.equals("sí")) {
            Sanitario nuevoSanitario = seleccionarSanitarioResponsable();
            if (nuevoSanitario != null) {
                existente.setSanitarioResponsable(nuevoSanitario);
            }
        }

        // Cambiar participantes
        String cambiarParticipantes = leerTexto("¿Cambiar participantes? (s/n): ").trim().toLowerCase();
        if (cambiarParticipantes.equals("s") || cambiarParticipantes.equals("si") || cambiarParticipantes.equals("sí")) {
            List<Expedicionario> nuevosParticipantes = seleccionarParticipantes();
            existente.setExpedicionarios(nuevosParticipantes);
        }

        expedicionService.update(existente);
        System.out.println("✔ Expedición actualizada correctamente.");
    }

    private void verResumenExpedicion(Expedicion e) {
        System.out.println("\n--- Expedición actual ---");
        String montania = e.getMontania() != null ? e.getMontania().getNombre() : "N/A";
        String sanitario = e.getSanitarioResponsable() != null
                ? e.getSanitarioResponsable().getNombre() + " " + e.getSanitarioResponsable().getApellidos()
                : "N/A";
        int participantes = e.getExpedicionarios() != null ? e.getExpedicionarios().size() : 0;

        System.out.println("ID: " + e.getIdExpedicion());
        System.out.println("Montaña: " + montania);
        System.out.println("Sanitario responsable: " + sanitario);
        System.out.println("Participantes: " + participantes);
    }

    // ============================================================
    // 5. ELIMINAR
    // ============================================================

    private void eliminarExpedicion() {
        System.out.println("\n--- Eliminar expedición ---");
        String id = leerTexto("ID de la expedición: ");

        boolean ok = expedicionService.deleteById(id);

        if (ok) {
            System.out.println("✔ Expedición eliminada.");
        } else {
            System.out.println("No existe una expedición con ese ID.");
        }
    }
    // ============================================================
    // 6. CIMA
    // ============================================================

    private void mostrarExpedicionariosCima() {
        String id = leerTexto("Introduce el ID de la expedición: ");

        List<Expedicionario> coronadores =
                expedicionService.getExpedicionariosCimaById(id);

        if (coronadores.isEmpty()) {
            System.out.println("No hay expedicionarios que hayan coronado en esta expedición.");
            return;
        }

        System.out.println("\n--- Expedicionarios que han coronado ---");
        coronadores.forEach(exp ->
                System.out.println("- " + exp.getNombre() + " " + exp.getApellidos() +
                        " | DNI: " + exp.getDni().getNum())
        );
    }

    // ============================================================
    // 7. PARTICIPANTES
    // ============================================================

    private void mostrarExpedicionarios() {

    }

    // ============================================================
    // SELECCIÓN DE ENTIDADES RELACIONADAS
    // ============================================================

    private Montania seleccionarMontania() {
        List<Montania> montanias = montaniaService.findAll();

        if (montanias.isEmpty()) {
            System.out.println("No hay montañas disponibles.");
            return null;
        }

        System.out.println("\n--- Seleccionar montaña ---");
        for (int i = 0; i < montanias.size(); i++) {
            Montania m = montanias.get(i);
            System.out.println((i + 1) + ". " + m.getNombre() + " (" + m.getAltitud() + " m)");
        }

        int opcion = leerEntero("Elige una montaña (número): ");
        if (opcion < 1 || opcion > montanias.size()) {
            System.out.println("Opción no válida.");
            return null;
        }

        return montanias.get(opcion - 1);
    }

    private Sanitario seleccionarSanitarioResponsable() {
        List<Expedicionario> medicos =
                expedicionarioService.findByTipo(TipoExpedicionario.MEDICO);

        if (medicos.isEmpty()) {
            System.out.println("No hay sanitarios registrados.");
            return null;
        }

        System.out.println("\n--- Seleccionar sanitario responsable ---");
        List<Sanitario> sanitarios = new ArrayList<>();

        int index = 1;
        for (Expedicionario e : medicos) {
            if (e instanceof Sanitario s) {
                sanitarios.add(s);
                System.out.println(index + ". " + s.getNombre() + " " + s.getApellidos() +
                        " | DNI: " + (s.getDni() != null ? s.getDni().getNum() : "N/A"));
                index++;
            }
        }

        if (sanitarios.isEmpty()) {
            System.out.println("No hay sanitarios válidos.");
            return null;
        }

        int opcion = leerEntero("Elige un sanitario (número): ");
        if (opcion < 1 || opcion > sanitarios.size()) {
            System.out.println("Opción no válida.");
            return null;
        }

        return sanitarios.get(opcion - 1);
    }

    private List<Expedicionario> seleccionarParticipantes() {
        List<Expedicionario> todos = expedicionarioService.findAll();

        if (todos.isEmpty()) {
            System.out.println("No hay expedicionarios registrados.");
            return List.of();
        }

        System.out.println("\n--- Seleccionar participantes ---");
        for (int i = 0; i < todos.size(); i++) {
            Expedicionario e = todos.get(i);
            System.out.println((i + 1) + ". " +
                    e.getNombre() + " " + e.getApellidos() +
                    " | DNI: " + (e.getDni() != null ? e.getDni().getNum() : "N/A") +
                    " | Tipo: " + e.getTipoExpedicionario());
        }

        System.out.println("Introduce los números de los participantes separados por comas (ej: 1,3,4).");
        String linea = leerTexto("Participantes: ");

        if (linea.isBlank()) {
            return List.of();
        }

        String[] partes = linea.split(",");
        List<Expedicionario> seleccionados = new ArrayList<>();

        for (String p : partes) {
            try {
                int idx = Integer.parseInt(p.trim());
                if (idx >= 1 && idx <= todos.size()) {
                    seleccionados.add(todos.get(idx - 1));
                } else {
                    System.out.println("Índice fuera de rango: " + idx);
                }
            } catch (NumberFormatException e) {
                System.out.println("Valor no válido: " + p.trim());
            }
        }

        return seleccionados;
    }

    // ============================================================
    // MÉTODOS AUXILIARES
    // ============================================================

    private int leerEntero(String mensaje) {
        System.out.print(mensaje);
        String linea = scanner.nextLine();
        try {
            return Integer.parseInt(linea);
        } catch (NumberFormatException e) {
            System.out.println("Valor no válido.");
            return leerEntero(mensaje);
        }
    }

    private String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return scanner.nextLine();
    }
}