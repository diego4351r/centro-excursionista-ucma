package ucma.gr16.infrastructure.gui;


import ucma.gr16.application.service.ExpedicionarioService;
import ucma.gr16.domain.model.*;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class ExpedicionarioView {

    private final Scanner scanner;
    private final ExpedicionarioService service;

    public ExpedicionarioView(Scanner scanner, ExpedicionarioService service) {
        this.scanner = scanner;
        this.service = service;
    }

    public void mostrarMenu() {
        boolean salir = false;

        while (!salir) {
            System.out.println("\n=== GESTIÓN DE EXPEDICIONARIOS ===");
            System.out.println("1. Listar expedicionarios");
            System.out.println("2. Consultar por DNI");
            System.out.println("3. Listar por tipo");
            System.out.println("4. Crear nuevo expedicionario");
            System.out.println("5. Actualizar expedicionario");
            System.out.println("6. Eliminar expedicionario");
            System.out.println("0. Volver al menú principal");

            int opcion = leerEntero("Selecciona una opción: ");

            switch (opcion) {
                case 1 -> listarExpedicionarios();
                case 2 -> consultarPorDni();
                case 3 -> listarPorTipo();
                case 4 -> crearExpedicionario();
                case 5 -> actualizarExpedicionario();
                case 6 -> eliminarExpedicionario();
                case 0 -> salir = true;
                default -> System.out.println("Opción no válida.");
            }
        }
    }

    // ============================================================
    // 1. LISTAR
    // ============================================================

    private void listarExpedicionarios() {
        System.out.println("\n--- Expedicionarios ---");
        List<Expedicionario> lista = service.findAll();

        if (lista.isEmpty()) {
            System.out.println("No hay expedicionarios registrados.");
            return;
        }

        lista.forEach(this::imprimirResumen);
    }

    private void imprimirResumen(Expedicionario e) {
        String tipo = e.getTipoExpedicionario() != null
                ? e.getTipoExpedicionario().name()
                : "DESCONOCIDO";

        System.out.print("- " + e.getNombre() + " " + e.getApellidos() +
                " | DNI: " + (e.getDni() != null ? e.getDni().getNum() : "N/A") +
                " | Tipo: " + tipo +
                " | Experiencia: " + e.getExperiencia());

        if (e instanceof Alpinista a) {
            System.out.print(" | Federado: " + a.isFederado());
        } else if (e instanceof Sanitario s) {
            System.out.print(" | Colegiado: " + s.isColegiado());
        }
        System.out.println();
    }

    // ============================================================
    // 2. CONSULTAR POR DNI
    // ============================================================

    private void consultarPorDni() {
        String dni = leerTexto("DNI: ");

        Optional<Expedicionario> opt = service.findByDni(dni);

        if (opt.isEmpty()) {
            System.out.println("No existe un expedicionario con ese DNI.");
            return;
        }

        Expedicionario e = opt.get();
        System.out.println("\n--- Detalles ---");
        imprimirResumen(e);
    }

    // ============================================================
    // 3. LISTAR POR TIPO
    // ============================================================

    private void listarPorTipo() {
        System.out.println("Tipos disponibles: ALPINISTA, MEDICO");
        String tipoStr = leerTexto("Tipo: ").toUpperCase();

        try {
            TipoExpedicionario tipo = TipoExpedicionario.valueOf(tipoStr);
            List<Expedicionario> lista = service.findByTipo(tipo);

            if (lista.isEmpty()) {
                System.out.println("No hay expedicionarios de tipo " + tipo);
                return;
            }

            lista.forEach(this::imprimirResumen);
        } catch (IllegalArgumentException e) {
            System.out.println("Tipo no válido.");
        }
    }

    // ============================================================
    // 4. CREAR
    // ============================================================

    private void crearExpedicionario() {
        System.out.println("\n--- Crear nuevo expedicionario ---");
        System.out.println("Tipos disponibles: ALPINISTA, MEDICO");
        String tipoStr = leerTexto("Tipo: ").toUpperCase();

        TipoExpedicionario tipo;
        try {
            tipo = TipoExpedicionario.valueOf(tipoStr);
        } catch (IllegalArgumentException e) {
            System.out.println("Tipo no válido.");
            return;
        }

        String dniStr = leerTexto("DNI: ");
        String nombre = leerTexto("Nombre: ");
        String apellido1 = leerTexto("Primer apellido: ");
        String apellido2 = leerTexto("Segundo apellido: ");

        System.out.println("Experiencia: PRINCIPIANTE, INTERMEDIO, AVANZADO");
        String expStr = leerTexto("Nivel de experiencia: ").toUpperCase();

        Experiencia experiencia;
        try {
            experiencia = Experiencia.valueOf(expStr);
        } catch (IllegalArgumentException e) {
            System.out.println("Experiencia no válida.");
            return;
        }

        Dni dni = new Dni();
        dni.setNum(dniStr);

        Expedicionario nuevo;

        switch (tipo) {
            case ALPINISTA -> {
                boolean federado = leerBooleano("¿Está federado? (s/n): ");
                Alpinista a = new Alpinista();
                a.setDni(dni);
                a.setNombre(nombre);
                a.setApellido1(apellido1);
                a.setApellido2(apellido2);
                a.setTipoExpedicionario(TipoExpedicionario.ALPINISTA);
                a.setExperiencia(experiencia);
                a.setFederado(federado);
                nuevo = a;
            }
            case MEDICO -> {
                boolean colegiado = leerBooleano("¿Está colegiado? (s/n): ");
                Sanitario s = new Sanitario();
                s.setDni(dni);
                s.setNombre(nombre);
                s.setApellido1(apellido1);
                s.setApellido2(apellido2);
                s.setTipoExpedicionario(TipoExpedicionario.MEDICO);
                s.setExperiencia(experiencia);
                s.setColegiado(colegiado);
                nuevo = s;
            }
            default -> {
                System.out.println("Tipo no soportado.");
                return;
            }
        }

        service.create(nuevo);
        System.out.println("✔ Expedicionario creado correctamente.");
    }

    // ============================================================
    // 5. ACTUALIZAR
    // ============================================================

    private void actualizarExpedicionario() {
        System.out.println("\n--- Actualizar expedicionario ---");
        String dniStr = leerTexto("DNI del expedicionario a actualizar: ");

        Optional<Expedicionario> opt = service.findByDni(dniStr);

        if (opt.isEmpty()) {
            System.out.println("No existe un expedicionario con ese DNI.");
            return;
        }

        Expedicionario existente = opt.get();
        imprimirResumen(existente);

        String nuevoNombre = leerTexto("Nuevo nombre (enter para mantener): ");
        String nuevoApellido1 = leerTexto("Nuevo primer apellido (enter para mantener): ");
        String nuevoApellido2 = leerTexto("Nuevo segundo apellido (enter para mantener): ");

        System.out.println("Experiencia: PRINCIPIANTE, INTERMEDIO, AVANZADO");
        String expStr = leerTexto("Nueva experiencia (enter para mantener): ");

        if (!nuevoNombre.isBlank()) existente.setNombre(nuevoNombre);
        if (!nuevoApellido1.isBlank()) existente.setApellido1(nuevoApellido1);
        if (!nuevoApellido2.isBlank()) existente.setApellido2(nuevoApellido2);

        if (!expStr.isBlank()) {
            try {
                Experiencia nuevaExp = Experiencia.valueOf(expStr.toUpperCase());
                existente.setExperiencia(nuevaExp);
            } catch (IllegalArgumentException e) {
                System.out.println("Experiencia no válida. Se mantiene la anterior.");
            }
        }

        if (existente instanceof Alpinista a) {
            boolean federado = leerBooleano("¿Federado? (s/n, enter para mantener): ", a.isFederado());
            a.setFederado(federado);
        } else if (existente instanceof Sanitario s) {
            boolean colegiado = leerBooleano("¿Colegiado? (s/n, enter para mantener): ", s.isColegiado());
            s.setColegiado(colegiado);
        }

        service.update(existente);
        System.out.println("✔ Expedicionario actualizado correctamente.");
    }

    // ============================================================
    // 6. ELIMINAR
    // ============================================================

    private void eliminarExpedicionario() {
        System.out.println("\n--- Eliminar expedicionario ---");
        String dniStr = leerTexto("DNI: ");

        boolean ok = service.deleteByDni(dniStr);

        if (ok) {
            System.out.println("✔ Expedicionario eliminado.");
        } else {
            System.out.println("No existe un expedicionario con ese DNI.");
        }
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

    private boolean leerBooleano(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String resp = scanner.nextLine().trim().toLowerCase();
            if (resp.equals("s") || resp.equals("si") || resp.equals("sí")) return true;
            if (resp.equals("n") || resp.equals("no")) return false;
            System.out.println("Respuesta no válida. Usa s/n.");
        }
    }

    private boolean leerBooleano(String mensaje, boolean valorActual) {
        System.out.print(mensaje);
        String resp = scanner.nextLine().trim().toLowerCase();
        if (resp.isBlank()) return valorActual;
        if (resp.equals("s") || resp.equals("si") || resp.equals("sí")) return true;
        if (resp.equals("n") || resp.equals("no")) return false;
        System.out.println("Respuesta no válida. Se mantiene el valor actual.");
        return valorActual;
    }
}